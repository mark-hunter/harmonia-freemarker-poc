package net.fhirfactory.harmonia.freemarker.fundamentals;

import freemarker.template.TemplateMethodModelEx;
import freemarker.template.TemplateModelException;
import freemarker.template.TemplateNumberModel;
import freemarker.template.TemplateScalarModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Test fixture {@code apply}: the sole Java callback in TF-011-03, function-only output-independent processing.
 *
 * <p>It models a Java processing action reached only through {@link TemplateMethodModelEx}, with no custom directive.
 * It binds exactly two positional arguments, a string identifier followed by a number, records each accepted pair in
 * invocation order and returns an ordinary Java map {@code {success:true}} that FTL can test. It never touches the
 * template output, because a function has no access to the {@code Writer}.</p>
 *
 * <p>Instances are not thread-safe and belong to a single run.</p>
 */
final class ApplyMethod implements TemplateMethodModelEx {

    private int entryCount;
    private final List<String> acceptedPairs = new ArrayList<>();

    /**
     * Validates and records one {@code (identifier, number)} action.
     *
     * @param arguments positional argument models
     * @return a fresh Java map containing {@code success=true}
     * @throws TemplateModelException marked {@code arity}, {@code string} or {@code number} for invalid input
     */
    @Override
    public Object exec(@SuppressWarnings("rawtypes") List arguments) throws TemplateModelException {
        entryCount++;
        if (arguments.size() != 2) {
            throw new TemplateModelException("arity: apply requires exactly 2 arguments, got " + arguments.size());
        }
        if (!(arguments.get(0) instanceof TemplateScalarModel identifier)) {
            throw new TemplateModelException("string: apply identifier must be a string");
        }
        if (!(arguments.get(1) instanceof TemplateNumberModel number)) {
            throw new TemplateModelException("number: apply value must be a number");
        }
        BigDecimal value = new BigDecimal(number.getAsNumber().toString());
        acceptedPairs.add("(" + identifier.getAsString() + "," + value.stripTrailingZeros().toPlainString() + ")");

        Map<String, Object> result = new HashMap<>();
        result.put("success", Boolean.TRUE);
        return result;
    }

    /**
     * Returns the number of invocations, including any rejected ones.
     *
     * @return entry count
     */
    int entryCount() {
        return entryCount;
    }

    /**
     * Returns accepted pairs formatted as {@code "(identifier,value)"}.
     *
     * @return accepted pairs in invocation order
     */
    List<String> acceptedPairs() {
        return acceptedPairs;
    }
}
