package com.wms.api;

import static org.junit.jupiter.api.Assertions.*;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.ServerSocket;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Real HTTP, security, factories, services, business and PostgreSQL; no substituted application layers. */
@EnabledIfEnvironmentVariable(named="WMS_POSTGRES_TESTS",matches="true")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PortfolioHttpTest {
    private final PostgreSQLContainer database=new PostgreSQLContainer("postgres:18-alpine");
    private final JsonMapper json=new JsonMapper();
    private Process application;
    private String base;
    private Client admin;
    private long company;
    private long otherCompany;
    private long location;
    private long otherLocation;
    private long product;
    private long supplier;
    private long customer;

    @BeforeAll void start()throws Exception {
        database.start();
        int port;
        try(var socket=new ServerSocket(0)){port=socket.getLocalPort();}
        base="http://localhost:"+port;
        String password=UUID.randomUUID().toString();
        ProcessBuilder builder=new ProcessBuilder(Path.of(System.getProperty("java.home"),"bin","java").toString(),
            "-cp",System.getProperty("java.class.path"),"com.wms.WarehouseManagementApplication",
            "--server.port="+port);
        builder.environment().putAll(Map.of("DATABASE_URL",database.getJdbcUrl(),"DATABASE_USERNAME",database.getUsername(),
            "DATABASE_PASSWORD",database.getPassword(),"INITIAL_ADMIN_USERNAME","test_admin",
            "INITIAL_ADMIN_EMAIL","admin@example.test","INITIAL_ADMIN_PASSWORD",password,"SESSION_COOKIE_SECURE","false"));
        Path log=Path.of("target","portfolio-http.log");
        builder.redirectErrorStream(true).redirectOutput(log.toFile());
        application=builder.start();
        admin=new Client();
        long deadline=System.nanoTime()+Duration.ofSeconds(40).toNanos();
        boolean ready=false;
        while(System.nanoTime()<deadline && application.isAlive()) {
            try {
                if(admin.raw("GET","/actuator/health",null,false).statusCode()==200){ready=true;break;}
            } catch(Exception ignored) { /* Server is still starting. */ }
            Thread.sleep(150);
        }
        assertTrue(ready,()->"Application failed to start; see "+log);
        admin.login("test_admin",password);
        JsonNode me=admin.get("/api/auth/me");
        admin.send("GET","/api/warehouses?companyId=1",null,403);
        admin.send("PATCH","/api/users/"+me.get("id").asLong()+"/password/change",
            Map.of("version",me.get("version").asLong(),"currentPassword",password,"newPassword",UUID.randomUUID().toString()),200);
        JsonNode companies=admin.get("/api/operations/companies");
        company=companies.get(0).get("id").asLong();
        otherCompany=companies.get(1).get("id").asLong();
        long warehouse=admin.get("/api/warehouses?companyId="+company).get(0).get("id").asLong();
        long otherWarehouse=admin.get("/api/warehouses?companyId="+otherCompany).get(0).get("id").asLong();
        location=admin.get("/api/warehouses/"+warehouse+"/locations").get(0).get("id").asLong();
        otherLocation=admin.get("/api/warehouses/"+otherWarehouse+"/locations").get(0).get("id").asLong();
        product=admin.get("/api/catalog/products?search=SKU-LAPTOP").get("content").get(0).get("id").asLong();
        supplier=admin.get("/api/suppliers?companyId="+company).get(0).get("id").asLong();
        customer=admin.get("/api/customers?companyId="+company).get(0).get("id").asLong();
    }

    @AfterAll void stop()throws Exception {
        if(application!=null) {
            application.destroy();
            if(!application.waitFor(10,java.util.concurrent.TimeUnit.SECONDS))application.destroyForcibly();
        }
        database.stop();
    }

    @Test void purchaseReceiptSalesDispatchAndReplayProtection()throws Exception {
        JsonNode order=admin.send("POST","/api/purchases",Map.of("companyId",company,"supplierId",supplier,
            "orderNumber",UUID.randomUUID().toString(),"lines",new Object[]{Map.of("productId",product,"orderedQuantity",4)}),200);
        String path="/api/purchases/"+order.get("id").asLong()+"/receive";
        long line=order.get("lines").get(0).get("id").asLong();
        var request=Map.of("version",order.get("version").asLong(),"locationId",location,"lines",new Object[]{Map.of("lineId",line,"quantity",2)});
        JsonNode partial=admin.send("POST",path,request,200);
        assertEquals("DRAFT",partial.get("status").asText());
        admin.send("POST",path,request,409);
        JsonNode complete=admin.send("POST",path,Map.of("version",partial.get("version").asLong(),"locationId",location,
            "lines",new Object[]{Map.of("lineId",line,"quantity",2)}),200);
        assertEquals("RECEIVED",complete.get("status").asText());

        JsonNode sale=admin.send("POST","/api/sales",Map.of("companyId",company,"customerId",customer,
            "orderNumber",UUID.randomUUID().toString(),"lines",new Object[]{Map.of("productId",product,"quantity",4)}),200);
        String dispatch="/api/sales/"+sale.get("id").asLong()+"/dispatch";
        long salesLine=sale.get("lines").get(0).get("id").asLong();
        var dispatchBody=Map.of("version",sale.get("version").asLong(),"locationId",location,
            "lines",new Object[]{Map.of("lineId",salesLine,"quantity",2)});
        JsonNode salesPartial=admin.send("POST",dispatch,dispatchBody,200);
        assertEquals("DRAFT",salesPartial.get("status").asText());
        admin.send("POST",dispatch,dispatchBody,409);
        admin.send("POST",dispatch,Map.of("version",salesPartial.get("version").asLong(),"locationId",otherLocation,
            "lines",new Object[]{Map.of("lineId",salesLine,"quantity",2)}),403);
        JsonNode salesComplete=admin.send("POST",dispatch,Map.of("version",salesPartial.get("version").asLong(),"locationId",location,
            "lines",new Object[]{Map.of("lineId",salesLine,"quantity",2)}),200);
        assertEquals("DISPATCHED",salesComplete.get("status").asText());
    }

    @Test void membershipsAreAuthoritativeAndRevocationIsImmediate()throws Exception {
        String name="viewer_"+UUID.randomUUID().toString().substring(0,8);
        String password=UUID.randomUUID().toString();
        JsonNode user=admin.send("POST","/api/users",Map.of("username",name,"email",name+"@example.test",
            "displayName","Viewer","password",password,"systemRole","USER","mustChangePassword",false),200);
        long userId=user.get("id").asLong();
        JsonNode membership=admin.send("POST","/api/memberships",Map.of("userId",userId,"companyId",company,"role","VIEWER"),200);
        Client viewer=new Client();
        viewer.login(name,password);
        assertEquals(1,viewer.get("/api/operations/companies").size());
        viewer.send("GET","/api/warehouses?companyId="+otherCompany,null,403);
        viewer.send("GET","/api/inventory/balances?locationId="+otherLocation,null,403);
        viewer.send("GET","/api/reports/movements.csv",null,403);
        viewer.send("GET","/api/dashboard",null,403);
        viewer.get("/api/dashboard?companyId="+company);
        viewer.send("POST","/api/inventory/receive",Map.of("locationId",location,"productId",product,"quantity",1),403);
        viewer.send("POST","/api/catalog/categories",Map.of("code","DENIED","name","Denied"),403);
        membership=admin.send("PATCH","/api/memberships/"+membership.get("id").asLong(),
            Map.of("version",membership.get("version").asLong(),"role","MEMBER","active",true),200);
        viewer.send("POST","/api/inventory/receive",Map.of("locationId",location,"productId",product,"quantity",1),200);
        admin.send("PATCH","/api/memberships/"+membership.get("id").asLong(),
            Map.of("version",membership.get("version").asLong(),"role","MEMBER","active",false),200);
        viewer.send("GET","/api/warehouses?companyId="+company,null,403);
        viewer.send("GET","/api/companies/"+company,null,403);
    }

    @Test void stockRulesOwnershipAndCsrf()throws Exception {
        admin.send("POST","/api/inventory/transfer",Map.of("fromLocationId",location,"toLocationId",otherLocation,
            "productId",product,"quantity",1),403);
        admin.send("POST","/api/purchases",Map.of("companyId",otherCompany,"supplierId",supplier,
            "orderNumber","CROSS","lines",new Object[]{Map.of("productId",product,"orderedQuantity",1)}),403);
        admin.send("POST","/api/inventory/dispatch",Map.of("locationId",location,"productId",product,"quantity",-1),400);
        admin.send("POST","/api/inventory/dispatch",Map.of("locationId",location,"productId",product,"quantity",999999),400);
        admin.send("POST","/api/inventory/receive",Map.of("locationId",location,"productId",product,"quantity",0.5),400);
        assertEquals(403,admin.raw("POST","/api/inventory/receive",Map.of("locationId",location,"productId",product,"quantity",1),false).statusCode());
        assertEquals(401,new Client().raw("GET","/api/warehouses?companyId="+company,null,false).statusCode());
        assertTrue(admin.raw("GET","/api/reports/movements.csv?companyId="+company,null,false).body().startsWith("id,locationId"));
    }

    @Test void concurrentDispatchCannotOversell()throws Exception {
        long warehouse=admin.get("/api/warehouses?companyId="+company).get(0).get("id").asLong();
        JsonNode created=admin.send("POST","/api/warehouses/"+warehouse+"/locations",
            Map.of("code",UUID.randomUUID().toString().substring(0,8),"name","Concurrency test"),200);
        long isolated=created.get("id").asLong();
        admin.send("POST","/api/inventory/receive",Map.of("locationId",isolated,"productId",product,"quantity",1),200);
        admin.csrf();
        var body=Map.of("locationId",isolated,"productId",product,"quantity",1);
        var first=CompletableFuture.supplyAsync(()->admin.rawUnchecked("POST","/api/inventory/dispatch",body));
        var second=CompletableFuture.supplyAsync(()->admin.rawUnchecked("POST","/api/inventory/dispatch",body));
        var statuses=java.util.stream.Stream.of(first.join().statusCode(),second.join().statusCode()).sorted().toList();
        assertEquals(java.util.List.of(200,400),statuses);
        assertEquals(0,admin.get("/api/inventory/balances?locationId="+isolated).get(0).get("quantity").decimalValue().signum());
    }

    private final class Client {
        private final HttpClient http=HttpClient.newBuilder().cookieHandler(new CookieManager(null,CookiePolicy.ACCEPT_ALL)).build();
        private String token;
        void csrf()throws Exception {token=get("/api/auth/csrf").get("token").asText();}
        void login(String username,String password)throws Exception {
            csrf();
            var request=HttpRequest.newBuilder(URI.create(base+"/api/auth/login"))
                .header("Content-Type","application/x-www-form-urlencoded").header("X-XSRF-TOKEN",token)
                .POST(HttpRequest.BodyPublishers.ofString("username="+URLEncoder.encode(username,StandardCharsets.UTF_8)
                    +"&password="+URLEncoder.encode(password,StandardCharsets.UTF_8))).build();
            assertEquals(200,http.send(request,HttpResponse.BodyHandlers.ofString()).statusCode());
            csrf();
        }
        JsonNode get(String path)throws Exception{return send("GET",path,null,200);}
        JsonNode send(String method,String path,Object body,int expected)throws Exception {
            var response=raw(method,path,body,true);
            assertEquals(expected,response.statusCode(),()->method+" "+path+": "+response.body());
            return response.body().isBlank()?json.nullNode():json.readTree(response.body());
        }
        HttpResponse<String> rawUnchecked(String method,String path,Object body) {
            try{return raw(method,path,body,true);}catch(Exception failure){throw new RuntimeException(failure);}
        }
        HttpResponse<String> raw(String method,String path,Object body,boolean csrf)throws Exception {
            var builder=HttpRequest.newBuilder(URI.create(base+path)).timeout(Duration.ofSeconds(20));
            if(csrf && token!=null)builder.header("X-XSRF-TOKEN",token);
            if(body!=null)builder.header("Content-Type","application/json");
            return http.send(builder.method(method,body==null?HttpRequest.BodyPublishers.noBody()
                :HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body))).build(),HttpResponse.BodyHandlers.ofString());
        }
    }
}
