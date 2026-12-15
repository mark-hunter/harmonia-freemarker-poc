package net.fhirfactory.harmonia.freemarker.fundamentals;

import freemarker.core.Environment;
import freemarker.template.TemplateDirectiveBody;
import freemarker.template.TemplateDirectiveModel;
import freemarker.template.TemplateModel;
import freemarker.template.TemplateModelException;

import java.util.Map;

/**
 * Test fixture {@code failDirective}: a Java-backed FTL directive that always fails (TF-012-04).
 *
 * <p>It models a Java failure that the callback has already translated into a {@link TemplateModelException}. The
 * cause is created by the test before processing, so the test can later find it by identity in the exception
 * chain that reaches the caller.</p>
 */
final class FailDirective implements TemplateDirectiveModel {

    private final IllegalStateException cause;
    private int entryCount;

    /**
     * @param cause the invocation-specific Java failure to attach as the exception cause
     */
    FailDirective(IllegalStateException cause) {
        this.cause = cause;
    }

    /**
     * Records the entry, then throws.
     *
     * @throws TemplateModelException always, carrying the supplied cause
     */
    @Override
    public void execute(Environment environment, @SuppressWarnings("rawtypes") Map parameters,
                        TemplateModel[] loopVars, TemplateDirectiveBody body) throws TemplateModelException {
        entryCount++;
        throw new TemplateModelException("fail-directive: simulated Java failure", cause);
    }

    /**
     * @return the number of invocations
     */
    int entryCount() {
        return entryCount;
    }
}
