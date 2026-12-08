package com.example.moneytransfer.architecture;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "com.example.moneytransfer")
class ArchitectureTest {

    @ArchTest
    static final ArchRule domainMustNotDependOnInfrastructure =
            noClasses()
                    .that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "..adapter..",
                            "..application..",
                            "org.springframework..",
                            "jakarta.persistence..");

    @ArchTest
    static final ArchRule applicationMustNotDependOnAdapterImplementations =
            noClasses()
                    .that().resideInAPackage("..application..")
                    .should().dependOnClassesThat().resideInAPackage("..adapter..");

    @ArchTest
    static final ArchRule controllersMustNotUsePersistenceRepositories =
            noClasses()
                    .that().resideInAPackage("..adapter.in.web.controller..")
                    .should().dependOnClassesThat().resideInAPackage(
                            "..adapter.out.persistence.repository..");

    @ArchTest
    static final ArchRule adaptersMustImplementApplicationPorts =
            noClasses()
                    .that().resideInAPackage("..adapter.out.persistence..")
                    .should().dependOnClassesThat().resideInAPackage("..adapter.in..");
}
