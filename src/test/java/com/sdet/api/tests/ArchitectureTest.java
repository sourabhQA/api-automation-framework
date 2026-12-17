package com.sdet.api.tests;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.testng.annotations.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/** Fails the build if someone breaks the design. Needs no network. */
public class ArchitectureTest {

    private static final JavaClasses CODE =
            new ClassFileImporter().importPackages("com.sdet.api");

    @Test
    public void packagesHaveNoLoops() {
        slices().matching("com.sdet.api.(*)..").should().beFreeOfCycles().check(CODE);
    }

    @Test
    public void testsNeverBuildRequests() {
        noClasses().that().resideInAPackage("..tests..")
                .should().dependOnClassesThat().resideInAnyPackage("..client..", "..auth..")
                .check(CODE);
    }

    @Test
    public void clientDoesNotKnowHigherLayers() {
        noClasses().that().resideInAPackage("..client..")
                .should().dependOnClassesThat().resideInAnyPackage("..auth..", "..services..")
                .check(CODE);
    }
}
