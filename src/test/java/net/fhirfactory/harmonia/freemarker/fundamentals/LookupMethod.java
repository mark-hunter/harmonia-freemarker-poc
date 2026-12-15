package net.fhirfactory.harmonia.freemarker.fundamentals;

import freemarker.template.TemplateMethodModelEx;
import freemarker.template.TemplateModelException;
import freemarker.template.TemplateScalarModel;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Test fixture {@code lookup}: a Java-backed FTL function that returns structured or absent information (TF-010-02).
 *
 * <p>For key {@code A} it returns an ordinary Java map {@code {active:true, values:[4,7]}}. FreeMarker's object
 * wrapper exposes the map as a hash, the {@code Boolean} as an FTL boolean and the list as a sequence. For key
 * {@code Z} it returns Java {@code null}, which FTL sees as a <em>missing</em> value, so the {@code !} default
 * operator applies.</p>
 *
 * <p>Instances are not thread-safe and belong to a single test.</p>
 */
final class LookupMethod implements TemplateMethodModelEx {

    private int entryCount;
    private final List<String> keys = new ArrayList<>();

    /**
     * Counts each attempt, records only validated keys and returns the matching structured result.
     *
     * @param arguments positional argument models, which must hold exactly one string
     * @return a fresh Java map for {@code A}, otherwise {@code null}
     * @throws TemplateModelException marked {@code arity} or {@code string} for invalid input
     */
    @Override
    public Object exec(@SuppressWarnings("rawtypes") List arguments) throws TemplateModelException {
        entryCount++;
        if (arguments.size() != 1) {
            throw new TemplateModelException("arity: lookup requires exactly 1 argument, got " + arguments.size());
        }
        if (!(arguments.get(0) instanceof TemplateScalarModel keyModel)) {
            throw new TemplateModelException("string: lookup key must be a string");
        }
        String key = keyModel.getAsString();
        keys.add(key);
        if ("A".equals(key)) {
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("active", Boolean.TRUE);
            result.put("values", List.of(4, 7));
            return result;
        }
        return null;
    }

    /**
     * @return all invocation attempts, including those rejected during validation
     */
    int entryCount() {
        return entryCount;
    }

    /**
     * Returns the accepted keys in invocation order.
     *
     * @return recorded keys
     */
    List<String> keys() {
        return keys;
    }
}
