package net.fhirfactory.harmonia.freemarker.fundamentals;

import freemarker.template.TemplateMethodModelEx;
import freemarker.template.TemplateModelException;

import java.util.List;

/**
 * Test fixture {@code failMethod}: a Java-backed FTL function that always fails (TF-012-03).
 *
 * <p>It models a Java failure that the callback has already translated into a {@link TemplateModelException}. The
 * cause is created by the test before processing, so the test can later find it by identity in the exception
 * chain that reaches the caller.</p>
 */
final class FailMethod implements TemplateMethodModelEx {

    private final IllegalStateException cause;
    private int entryCount;

    /**
     * @param cause the invocation-specific Java failure to attach as the exception cause
     */
    FailMethod(IllegalStateException cause) {
        this.cause = cause;
    }

    /**
     * Records the entry, then throws.
     *
     * @param arguments ignored, because the function takes no arguments
     * @return never returns normally
     * @throws TemplateModelException always, carrying the supplied cause
     */
    @Override
    public Object exec(@SuppressWarnings("rawtypes") List arguments) throws TemplateModelException {
        entryCount++;
        throw new TemplateModelException("fail-method: simulated Java failure", cause);
    }

    /**
     * @return the number of invocations
     */
    int entryCount() {
        return entryCount;
    }
}
