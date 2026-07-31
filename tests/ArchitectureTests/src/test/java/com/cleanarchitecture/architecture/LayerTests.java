package com.cleanarchitecture.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Enforces the Clean Architecture dependency rule: all dependencies point inward.
 * A violation here fails the build - fix the dependency, never the test.
 */
class LayerTests {

    private static final String SHARED_KERNEL = "com.cleanarchitecture.sharedkernel..";
    private static final String DOMAIN = "com.cleanarchitecture.domain..";
    private static final String APPLICATION = "com.cleanarchitecture.application..";
    private static final String INFRASTRUCTURE = "com.cleanarchitecture.infrastructure..";
    private static final String WEB_API = "com.cleanarchitecture.webapi..";

    private static JavaClasses allClasses;

    @BeforeAll
    static void importClasses() {
        allClasses = new ClassFileImporter()
            .withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages("com.cleanarchitecture");
    }

    @Test
    void sharedKernel_shouldDependOnNothingButJava() {
        classes()
            .that().resideInAPackage(SHARED_KERNEL)
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage(SHARED_KERNEL, "java..")
            .check(allClasses);
    }

    @Test
    void domain_shouldDependOnlyOnSharedKernelAndJava() {
        classes()
            .that().resideInAPackage(DOMAIN)
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage(DOMAIN, SHARED_KERNEL, "java..")
            .check(allClasses);
    }

    @Test
    void domain_shouldBeFrameworkFree() {
        noClasses()
            .that().resideInAPackage(DOMAIN)
            .should().dependOnClassesThat()
            .resideInAnyPackage("org.springframework..", "jakarta.persistence..", "jakarta.validation..")
            .check(allClasses);
    }

    @Test
    void application_shouldNotDependOnInfrastructure() {
        noClasses()
            .that().resideInAPackage(APPLICATION)
            .should().dependOnClassesThat()
            .resideInAPackage(INFRASTRUCTURE)
            .check(allClasses);
    }

    @Test
    void application_shouldNotDependOnWebApi() {
        noClasses()
            .that().resideInAPackage(APPLICATION)
            .should().dependOnClassesThat()
            .resideInAPackage(WEB_API)
            .check(allClasses);
    }

    @Test
    void application_shouldNotDependOnPersistenceOrWebFrameworks() {
        noClasses()
            .that().resideInAPackage(APPLICATION)
            .should().dependOnClassesThat()
            .resideInAnyPackage("jakarta.persistence..", "org.springframework.web..", "org.springframework.data..")
            .check(allClasses);
    }

    @Test
    void infrastructure_shouldNotDependOnWebApi() {
        noClasses()
            .that().resideInAPackage(INFRASTRUCTURE)
            .should().dependOnClassesThat()
            .resideInAPackage(WEB_API)
            .check(allClasses);
    }
}
