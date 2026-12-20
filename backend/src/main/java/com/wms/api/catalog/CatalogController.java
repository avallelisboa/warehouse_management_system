package com.wms.api.catalog;

import java.math.BigDecimal;
import java.util.List;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.wms.configuration.IdentityPrincipal;
import com.wms.servicelayer.ServiceFactory;
import com.wms.servicelayer.catalog.CatalogCommands;
import com.wms.servicelayer.catalog.ICatalogService;

@RestController
@RequestMapping("/api/catalog")
public class CatalogController {
    private final ICatalogService catalogService;
    public CatalogController(){catalogService=ServiceFactory.getInstance().createCatalogService();}

    public record CategoryCreateRequest(Long parentId,@NotBlank String code,@NotBlank String name){}
    public record CategoryUpdateRequest(long version,Long parentId,@NotBlank String code,@NotBlank String name,boolean active){}
    public record UnitCreateRequest(@NotBlank String code,@NotBlank String name,int decimalPlaces){}
    public record UnitUpdateRequest(long version,@NotBlank String code,@NotBlank String name,int decimalPlaces,boolean active){}
    public record ProductCreateRequest(Long categoryId,@jakarta.validation.constraints.NotNull Long unitId,@NotBlank String sku,@NotBlank String name,String description,BigDecimal lowStockThreshold,List<String> barcodes){}
    public record ProductUpdateRequest(long version,Long categoryId,@jakarta.validation.constraints.NotNull Long unitId,@NotBlank String sku,@NotBlank String name,String description,boolean active,BigDecimal lowStockThreshold){}

    @GetMapping("/categories") public Object categories(@RequestParam(required=false)Boolean active)throws Exception{return catalogService.listCategories(active);}
    @PostMapping("/categories") @PreAuthorize("hasAnyRole('SYSTEM_ADMIN','USER')") public Object createCategory(@RequestBody CategoryCreateRequest request,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception{return catalogService.createCategory(new CatalogCommands.CategoryCreate(request.parentId(),request.code(),request.name()),actor.getUserId());}
    @PutMapping("/categories/{id}") @PreAuthorize("hasRole('SYSTEM_ADMIN')") public Object updateCategory(@PathVariable long id,@RequestBody CategoryUpdateRequest request,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception{return catalogService.updateCategory(id,new CatalogCommands.CategoryUpdate(request.version(),request.parentId(),request.code(),request.name(),request.active()),actor.getUserId());}

    @GetMapping("/units") public Object units(@RequestParam(required=false)Boolean active)throws Exception{return catalogService.listUnits(active);}
    @PostMapping("/units") @PreAuthorize("hasRole('SYSTEM_ADMIN')") public Object createUnit(@RequestBody UnitCreateRequest request,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception{return catalogService.createUnit(new CatalogCommands.UnitCreate(request.code(),request.name(),request.decimalPlaces()),actor.getUserId());}
    @PutMapping("/units/{id}") @PreAuthorize("hasRole('SYSTEM_ADMIN')") public Object updateUnit(@PathVariable long id,@RequestBody UnitUpdateRequest request,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception{return catalogService.updateUnit(id,new CatalogCommands.UnitUpdate(request.version(),request.code(),request.name(),request.decimalPlaces(),request.active()),actor.getUserId());}

    @GetMapping("/products") public Object searchProducts(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size,@RequestParam(defaultValue="name")String sortBy,@RequestParam(defaultValue="asc")String sortDirection,@RequestParam(required=false)String search,@RequestParam(required=false)Long categoryId,@RequestParam(required=false)Boolean active)throws Exception{return catalogService.searchProducts(new CatalogCommands.ProductSearch(page,size,sortBy,sortDirection,search,categoryId,active));}
    @GetMapping("/products/{id}") public Object findProduct(@PathVariable long id)throws Exception{return catalogService.findProduct(id);}
    @PostMapping("/products") @PreAuthorize("hasRole('SYSTEM_ADMIN')") public Object createProduct(@RequestBody ProductCreateRequest request,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception{return catalogService.createProduct(new CatalogCommands.ProductCreate(request.categoryId(),request.unitId(),request.sku(),request.name(),request.description(),request.lowStockThreshold(),request.barcodes()),actor.getUserId());}
    @PutMapping("/products/{id}") @PreAuthorize("hasRole('SYSTEM_ADMIN')") public Object updateProduct(@PathVariable long id,@RequestBody ProductUpdateRequest request,@AuthenticationPrincipal IdentityPrincipal actor)throws Exception{return catalogService.updateProduct(id,new CatalogCommands.ProductUpdate(request.version(),request.categoryId(),request.unitId(),request.sku(),request.name(),request.description(),request.active(),request.lowStockThreshold()),actor.getUserId());}
}
