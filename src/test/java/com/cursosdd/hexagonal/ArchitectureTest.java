package com.cursosdd.hexagonal;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "com.cursosdd.hexagonal", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    private static final String APPLICATION = "..hexagonal.application..";

    @ArchTest
    static final ArchRule applicationDoesNotDependOnAdaptersOrConfig = noClasses()
            .that().resideInAPackage(APPLICATION)
            .should().dependOnClassesThat().resideInAnyPackage("..hexagonal.adapters..", "..hexagonal.config..");

    @ArchTest
    static final ArchRule applicationDoesNotDependOnFrameworks = noClasses()
            .that().resideInAPackage(APPLICATION)
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "org.springframework.data.mongodb..", "feign..", "jakarta..");
}
