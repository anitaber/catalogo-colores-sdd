package pe.sdd.colorcatalog.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

/**
 * Reglas de arquitectura hexagonal (constitución, Principio IV; research R-01, R-13). T010.
 */
@AnalyzeClasses(
    packages = "pe.sdd.colorcatalog",
    importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

  private static final String DOMAIN = "pe.sdd.colorcatalog.domain..";
  private static final String APPLICATION = "pe.sdd.colorcatalog.application..";
  private static final String INFRASTRUCTURE = "pe.sdd.colorcatalog.infrastructure..";

  @ArchTest
  static final ArchRule domain_dependsOnNoFramework =
      noClasses()
          .that()
          .resideInAPackage(DOMAIN)
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              "org.springframework..",
              "jakarta.persistence..",
              "jakarta.transaction..",
              "jakarta.validation..",
              "org.hibernate..",
              "com.fasterxml.jackson..",
              "tools.jackson..");

  @ArchTest
  static final ArchRule application_dependsOnNoSpring =
      noClasses()
          .that()
          .resideInAPackage(APPLICATION)
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("org.springframework..");

  @ArchTest
  static final ArchRule dependencies_pointToTheDomain =
      layeredArchitecture()
          .consideringOnlyDependenciesInLayers()
          .layer("Domain").definedBy(DOMAIN)
          .layer("Application").definedBy(APPLICATION)
          .layer("Infrastructure").definedBy(INFRASTRUCTURE)
          .whereLayer("Infrastructure").mayNotBeAccessedByAnyLayer()
          .whereLayer("Application").mayOnlyBeAccessedByLayers("Infrastructure")
          .whereLayer("Domain").mayOnlyBeAccessedByLayers("Application", "Infrastructure");

  @ArchTest
  static final ArchRule jpaEntities_liveOnlyInPersistence =
      classes()
          .that()
          .areAnnotatedWith("jakarta.persistence.Entity")
          .should()
          .resideInAPackage("pe.sdd.colorcatalog.infrastructure.persistence..")
          .allowEmptyShould(true);

  @ArchTest
  static final ArchRule useCases_areInterfacesWithOnePublicMethod =
      classes()
          .that()
          .resideInAPackage("pe.sdd.colorcatalog.application.usecase..")
          .should()
          .beInterfaces()
          .andShould()
          .haveSimpleNameEndingWith("UseCase")
          .andShould(haveExactlyOnePublicMethod())
          .allowEmptyShould(true);

  @ArchTest
  static final ArchRule outputPorts_endWithPort =
      classes()
          .that()
          .resideInAPackage("pe.sdd.colorcatalog.domain.port..")
          .and()
          .areInterfaces()
          .should()
          .haveSimpleNameEndingWith("Port");

  @ArchTest
  static final ArchRule portImplementations_endWithAdapter =
      classes()
          .that()
          .implement(resideInDomainPort())
          .should()
          .haveSimpleNameEndingWith("Adapter")
          .allowEmptyShould(true);

  private static DescribedPredicate<JavaClass> resideInDomainPort() {
    return JavaClass.Predicates.resideInAPackage("pe.sdd.colorcatalog.domain.port..");
  }

  private static ArchCondition<JavaClass> haveExactlyOnePublicMethod() {
    return new ArchCondition<>("have exactly one public method") {
      @Override
      public void check(JavaClass item, ConditionEvents events) {
        long count =
            item.getMethods().stream()
                .filter(m -> m.getModifiers().contains(JavaModifier.PUBLIC))
                .count();
        if (count != 1) {
          events.add(
              SimpleConditionEvent.violated(
                  item, item.getName() + " tiene " + count + " métodos públicos"));
        }
      }
    };
  }
}
