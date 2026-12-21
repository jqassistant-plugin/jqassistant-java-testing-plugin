package org.jqassistant.plugin.java_testing.concept;

import java.util.List;
import java.util.stream.Collectors;

import com.buschmais.jqassistant.core.report.api.model.Column;
import com.buschmais.jqassistant.core.report.api.model.Result;
import com.buschmais.jqassistant.core.report.api.model.Row;
import com.buschmais.jqassistant.core.rule.api.model.Concept;
import com.buschmais.jqassistant.plugin.java.api.model.MethodDescriptor;
import com.buschmais.jqassistant.plugin.java.api.model.TypeDescriptor;
import com.buschmais.jqassistant.plugin.java.test.AbstractJavaPluginIT;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.AssertionsForClassTypes;
import org.assertj.core.api.ThrowableAssert;
import org.junit.jupiter.api.Test;

import static com.buschmais.jqassistant.core.report.api.model.Result.Status.SUCCESS;
import static com.buschmais.jqassistant.plugin.java.test.assertj.MethodDescriptorCondition.methodDescriptor;
import static com.buschmais.jqassistant.plugin.java.test.assertj.TypeDescriptorCondition.typeDescriptor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.type;

class AssertJIT extends AbstractJavaPluginIT {

    @Test
    void assertjAssertMethod() throws Exception {
        scanClasses(AssertExample.class);

        final Result<Concept> conceptResult = applyConcept("java-testing-assertj:AssertMethod");
        assertThat(conceptResult.getStatus()).isEqualTo(SUCCESS);

        store.beginTransaction();

        assertThat(conceptResult.getRows().size()).isEqualTo(3);
        assertThat(conceptResult.getRows()
                .get(0)
                .getColumns()
                .get("assertMethod")
                .getValue()).asInstanceOf(type(MethodDescriptor.class))
                .is(methodDescriptor(Assertions.class, "fail",  String.class));
        assertThat(conceptResult.getRows()
                .get(1)
                .getColumns()
                .get("assertMethod")
                .getValue()).asInstanceOf(type(MethodDescriptor.class))
                .is(methodDescriptor(Assertions.class, "assertThat", boolean.class));
        assertThat(conceptResult.getRows()
                .get(2)
                .getColumns()
                .get("assertMethod")
                .getValue()).asInstanceOf(type(MethodDescriptor.class))
                .is(methodDescriptor(AssertionsForClassTypes.class, "assertThatNoException"));
        verifyResultGraph();

        store.commitTransaction();
    }

    @Test
    void providedConceptAssertMethod() throws Exception {
        scanClasses(AssertExample.class);

        final Result<Concept> conceptResult = applyConcept("java:AssertMethod");
        assertThat(conceptResult.getStatus()).isEqualTo(SUCCESS);

        store.beginTransaction();

        final List<TypeDescriptor> declaringTypes = conceptResult.getRows().stream()
                .map(Row::getColumns)
                .map(columns -> columns.get("DeclaringType"))
                .map(Column::getValue)
                .map(TypeDescriptor.class::cast)
                .collect(Collectors.toList());
        assertThat(declaringTypes).haveExactly(1, typeDescriptor(Assertions.class));

        verifyResultGraph();

        store.commitTransaction();
    }

    // Expects an open transaction
    private void verifyResultGraph() throws NoSuchMethodException {
        final TestResult methodQueryResult = query(
                "MATCH (testMethod:Method)-[:INVOKES]->(assertMethod:Method) "
                        + "WHERE assertMethod:AssertJ:Assert "
                        + "RETURN testMethod, assertMethod");

        assertThat(methodQueryResult.<MethodDescriptor>getColumn("testMethod"))
                .haveExactly(1, methodDescriptor(AssertExample.class, "assertjAssertExampleMethod"));
        assertThat(methodQueryResult.<MethodDescriptor>getColumn("testMethod"))
                .haveExactly(1, methodDescriptor(AssertExample.class, "assertjFailExampleMethod"));
        assertThat(methodQueryResult.<MethodDescriptor>getColumn("testMethod"))
                .haveExactly(1, methodDescriptor(AssertExample.class, "assertjAssertThatNoExceptionExampleMethod"));

        assertThat(methodQueryResult.<MethodDescriptor>getColumn("assertMethod"))
                .haveExactly(1, methodDescriptor(Assertions.class, "assertThat", boolean.class));
        assertThat(methodQueryResult.<MethodDescriptor>getColumn("assertMethod"))
                .haveExactly(1, methodDescriptor(Assertions.class, "fail", String.class));
        assertThat(methodQueryResult.<MethodDescriptor>getColumn("assertMethod"))
                .haveExactly(1, methodDescriptor(AssertionsForClassTypes.class, "assertThatNoException"));
    }

}
