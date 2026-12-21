package org.jqassistant.plugin.java_testing.concept;

import org.assertj.core.api.Assertions;
import org.camunda.bpm.engine.repository.ProcessDefinition;
import org.camunda.bpm.engine.test.assertions.bpmn.BpmnAwareTests;
import org.mockito.BDDMockito;
import org.mockito.InOrder;
import org.mockito.MockedStatic;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.wildfly.common.Assert;
import org.xmlunit.assertj.XmlAssert;
import reactor.test.StepVerifier;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatNoException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Example class used by integration tests.
 */
public class AssertExample {

    void assertjAssertExampleMethod() {
        Assertions.assertThat(true).isTrue();
    }

    void assertjFailExampleMethod() { Assertions.fail("fail"); }

    void assertjAssertThatNoExceptionExampleMethod() {
        assertThatNoException().isThrownBy(() -> {});
    }

    void xmlAssertExampleMethod() {
        XmlAssert.assertThat("<nop/>").and("<nop />").normalizeWhitespace().areSimilar();
    }


    void mockitoVerifyExampleMethod() {
        verify(mock(Object.class).equals(any(Object.class)));
    }

    void mockitoInOrderVerifyExampleMethod() {
        final Object mock1 = mock(Object.class);
        final Object mock2 = mock(Object.class);
        final InOrder inOrder = inOrder(mock1, mock2);
        inOrder.verify(mock1).toString();
        inOrder.verify(mock2).toString();
    }

    private static final String test = "testString";

    void mockedStaticVerifyExampleMethod() {
        try (MockedStatic<String> mocked = mockStatic(String.class)) {
            mocked.verify(() -> test.equals("testString"));
        }
    }

    void bddMockitoThenShouldExampleMethod() {
        BDDMockito.then(mock(Object.class)).shouldHaveNoInteractions();
    }

    void camundaBpmnAssertExampleMethod() {
        ProcessDefinition processDefinition = mock(ProcessDefinition.class);
        BpmnAwareTests.assertThat(processDefinition).hasActiveInstances(0);
    }

    void projectReactorAssertExampleMethod() {
        StepVerifier.create(null).expectComplete().verify();
    }

    void wildflyAssertExampleMethod() {
        Assert.assertTrue(true);
    }

    void springWebTestClientAssertExampleMethod() {
        WebTestClient webTestClient = mock(WebTestClient.class);
        webTestClient.get().exchange().expectStatus().isOk();
    }

}