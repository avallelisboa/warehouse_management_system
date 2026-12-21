package com.wms.architectural;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

@AnalyzeClasses(packages = "com.wms")
public class ArchitectureTest {
    @ArchTest
    static final ArchRule business_must_not_depend_on_outer_layers = noClasses()
        .that().resideInAPackage("com.wms.business..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "com.wms.api..", "com.wms.servicelayer..", "com.wms.dataaccess..")
        .because("BusinessLayer depends only on storage-independent contracts");

    @ArchTest
    static final ArchRule ordinary_services_must_not_depend_on_dataaccess = noClasses()
        .that().resideInAPackage("com.wms.servicelayer..")
        .and().areNotAssignableTo(com.wms.servicelayer.ServiceFactory.class)
        .and().areNotAssignableTo(com.wms.servicelayer.DefaultServiceFactory.class)
        .should().dependOnClassesThat().resideInAPackage("com.wms.dataaccess..")
        .because("ordinary ServiceLayer implementations must not access persistence");

    @ArchTest
    static final ArchRule api_must_not_depend_on_business_domain_or_dataaccess = noClasses()
        .that().resideInAPackage("com.wms.api..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "com.wms.business.identity..", "com.wms.business.catalog..", "com.wms.business.operations..",
            "com.wms.business.reporting..", "com.wms.business.repositories..", "com.wms.dataaccess..")
        .allowEmptyShould(true)
        .because("API must communicate through ServiceLayer contracts");

    @ArchTest
    static final ArchRule persistence_types_must_stay_in_dataaccess = noClasses()
        .that().resideOutsideOfPackage("com.wms.dataaccess..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "jakarta.persistence..", "org.hibernate..")
        .because("persistence-specific types must remain in DataAccessLayer");

    @ArchTest
    static final ArchRule ordinary_service_and_business_must_not_access_factories = noClasses()
        .that().resideInAPackage("com.wms.servicelayer..")
        .or().resideInAPackage("com.wms.business..")
        .and().areNotAssignableTo(com.wms.servicelayer.ServiceFactory.class)
        .and().areNotAssignableTo(com.wms.servicelayer.DefaultServiceFactory.class)
        .should().dependOnClassesThat().haveSimpleNameEndingWith("Factory")
        .because("only ServiceFactory may compose factories and ordinary implementations must not access them");

    @ArchTest
    static final ArchRule service_factory_may_compose_dataaccess = classes()
        .that().areAssignableTo(com.wms.servicelayer.ServiceFactory.class)
        .should().onlyDependOnClassesThat()
        .resideInAnyPackage("com.wms.servicelayer..", "com.wms.dataaccess..", "com.wms.business.identity..", "com.wms.business.catalog..", "com.wms.business.operations..", "com.wms.business.repositories..", "java..", "org.springframework..")
        .allowEmptyShould(true)
        .because("ServiceFactory composition is the approved factory exception");

    @ArchTest
    static final ArchRule api_may_access_only_service_and_http_infrastructure = noClasses()
        .that().resideInAPackage("com.wms.api..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "com.wms.business.identity..", "com.wms.business.catalog..", "com.wms.business.operations..",
            "com.wms.business.reporting..", "com.wms.business.repositories..", "com.wms.dataaccess..")
        .allowEmptyShould(true)
        .because("controllers must use ServiceLayer contracts and approved ServiceFactory access");

    @ArchTest
    static final ArchRule dataaccess_must_not_depend_on_api_service_or_configuration = noClasses()
        .that().resideInAPackage("com.wms.dataaccess..")
        .should().dependOnClassesThat().resideInAnyPackage("com.wms.api..", "com.wms.servicelayer..", "com.wms.configuration..")
        .because("DataAccessLayer may not depend upward into application layers");
}
