package net.fhirfactory.harmonia.freemarker.fundamentals;

import freemarker.template.TemplateMethodModelEx;
import freemarker.template.TemplateModel;
import freemarker.template.TemplateModelException;
import freemarker.template.TemplateNumberModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Test fixture {@code subtract}: a Java-backed FTL function used by TF-008, TF-010, TF-011 and TF-012.
 *
 * <p>FreeMarker calls {@link #exec(List)} with the evaluated arguments in source order, already wrapped as
 * {@link TemplateModel}s. There are no parameter names. The fixture records each entry before validating anything,
 * then records only accepted pairs. This lets tests tell "Java was reached" apart from "Java accepted the input".</p>
 *
 * <p>Accepted numbers are recorded in canonical decimal text, such as {@code "(9,4)"}, so assertions do not depend
 * on the concrete {@link Number} subclass FreeMarker supplies. FTL literals arrive as {@code BigDecimal}, while
 * wrapped Java values keep their own type.</p>
 *
 * <p>Instances are not thread-safe and belong to a single test.</p>
 */
final class SubtractMethod implements TemplateMethodModelEx {

    private final List<List<?>> entries = new ArrayList<>();
    private final List<String> acceptedPairs = new ArrayList<>();

    /**
     * Requires exactly two numeric arguments and returns the first minus the second.
     *
     * @param arguments positional argument models supplied by FreeMarker
     * @return the difference as a plain Java {@link BigDecimal}, which FreeMarker wraps as an FTL number
     * @throws TemplateModelException marked {@code arity} when there are not exactly two arguments, or
     *                                {@code number} when an argument is not a {@link TemplateNumberModel}
     */
    @Override
    public Object exec(@SuppressWarnings("rawtypes") List arguments) throws TemplateModelException {
        entries.add(List.copyOf(arguments));
        if (arguments.size() != 2) {
            throw new TemplateModelException("arity: subtract requires exactly 2 arguments, got " + arguments.size());
        }
        BigDecimal first = toNumber(arguments.get(0));
        BigDecimal second = toNumber(arguments.get(1));
        acceptedPairs.add("(" + canonical(first) + "," + canonical(second) + ")");
        return first.subtract(second);
    }

    /**
     * Returns the argument model lists received by every invocation, including rejected ones.
     *
     * @return entry records in invocation order
     */
    List<List<?>> entries() {
        return entries;
    }

    /**
     * Returns only the pairs that passed validation, formatted as {@code "(first,second)"}.
     *
     * @return accepted pairs in invocation order
     */
    List<String> acceptedPairs() {
        return acceptedPairs;
    }

    private static BigDecimal toNumber(Object argument) throws TemplateModelException {
        if (!(argument instanceof TemplateNumberModel numberModel)) {
            throw new TemplateModelException("number: subtract expected a number but received "
                    + (argument == null ? "null" : argument.getClass().getName()));
        }
        return new BigDecimal(numberModel.getAsNumber().toString());
    }

    private static String canonical(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
