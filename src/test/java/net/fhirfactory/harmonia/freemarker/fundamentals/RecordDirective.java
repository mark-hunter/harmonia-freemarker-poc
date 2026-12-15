package net.fhirfactory.harmonia.freemarker.fundamentals;

import freemarker.core.Environment;
import freemarker.template.TemplateDirectiveBody;
import freemarker.template.TemplateDirectiveModel;
import freemarker.template.TemplateModel;
import freemarker.template.TemplateModelException;
import freemarker.template.TemplateNumberModel;
import freemarker.template.TemplateScalarModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Test fixture {@code record}: a Java-backed FTL directive, invoked as {@code <@record id="A" qty=2/>}.
 *
 * <p>Unlike a function, a {@link TemplateDirectiveModel} receives <em>named</em> parameters in a map, plus the
 * loop-variable array and the optional nested body, and its {@code execute} method returns nothing. The fixture
 * stands in for an observable Java action: it appends the decoded {@code (id,qty)} pair to an in-memory list and
 * writes nothing to the output.</p>
 *
 * <p>Each entry is recorded before validation, together with the body and the number of loop variables FreeMarker
 * supplied. Only accepted pairs reach {@link #acceptedPairs()}. Instances are not thread-safe. Each test creates its
 * own, except TF-013-02, which shares one instance across sequential calls on purpose.</p>
 */
final class RecordDirective implements TemplateDirectiveModel {

    private static final Set<String> PARAMETER_NAMES = Set.of("id", "qty");

    private final List<TemplateDirectiveBody> bodies = new ArrayList<>();
    private final List<Integer> loopVariableCounts = new ArrayList<>();
    private final List<String> acceptedPairs = new ArrayList<>();

    /**
     * Validates exactly {@code id} (string) and {@code qty} (number), then records the pair.
     *
     * @param environment the processing environment, which this fixture does not use
     * @param parameters  named parameter models in FreeMarker's raw map type
     * @param loopVars    loop-variable slots, expected to be empty
     * @param body        nested content, expected to be {@code null}
     * @throws TemplateModelException marked {@code unknown-name} for an unexpected parameter name,
     *                                {@code missing-qty} or {@code missing-id} for an omitted parameter, or
     *                                {@code string} or {@code number} for a value of the wrong type
     */
    @Override
    public void execute(Environment environment, @SuppressWarnings("rawtypes") Map parameters,
                        TemplateModel[] loopVars, TemplateDirectiveBody body) throws TemplateModelException {
        bodies.add(body);
        loopVariableCounts.add(loopVars.length);

        for (Object name : parameters.keySet()) {
            if (!PARAMETER_NAMES.contains(name)) {
                throw new TemplateModelException("unknown-name: record does not accept parameter " + name);
            }
        }
        if (!parameters.containsKey("qty")) {
            throw new TemplateModelException("missing-qty: record requires parameter qty");
        }
        if (!parameters.containsKey("id")) {
            throw new TemplateModelException("missing-id: record requires parameter id");
        }
        if (!(parameters.get("id") instanceof TemplateScalarModel id)) {
            throw new TemplateModelException("string: record parameter id must be a string");
        }
        if (!(parameters.get("qty") instanceof TemplateNumberModel qty)) {
            throw new TemplateModelException("number: record parameter qty must be a number");
        }
        BigDecimal quantity = new BigDecimal(qty.getAsNumber().toString());
        acceptedPairs.add("(" + id.getAsString() + "," + quantity.stripTrailingZeros().toPlainString() + ")");
    }

    /**
     * Returns the number of times FreeMarker entered this directive, including rejected calls.
     *
     * @return entry count
     */
    int entryCount() {
        return bodies.size();
    }

    /**
     * Returns the nested body received by each entry. Self-closing calls supply {@code null}.
     *
     * @return bodies in invocation order, possibly containing {@code null}
     */
    List<TemplateDirectiveBody> bodies() {
        return bodies;
    }

    /**
     * Returns the length of the loop-variable array received by each entry.
     *
     * @return loop-variable counts in invocation order
     */
    List<Integer> loopVariableCounts() {
        return loopVariableCounts;
    }

    /**
     * Returns the accepted pairs formatted as {@code "(id,qty)"}.
     *
     * @return accepted pairs in invocation order
     */
    List<String> acceptedPairs() {
        return acceptedPairs;
    }
}
