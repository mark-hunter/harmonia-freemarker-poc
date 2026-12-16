package net.fhirfactory.harmonia.processing;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Predicate;

/** Test capability that records entry before any fixture validation or injected failure. */
final class RecordingFunction implements ProcessingFunction {

    final ProcessingFunctionDefinition definition;
    final AtomicInteger definitionReads = new AtomicInteger();
    private final AtomicInteger globalEntries;
    final AtomicInteger entries = new AtomicInteger();
    final AtomicInteger acceptedCalls = new AtomicInteger();
    final List<List<Fixtures.Pair>> observedArguments = new ArrayList<>();
    final List<List<Fixtures.Pair>> acceptedArguments = new ArrayList<>();
    final List<List<Fixtures.Pair>> postHookArguments = new ArrayList<>();
    final List<Map<Integer, String>> received = new ArrayList<>();
    final List<Attempt> attemptedReturns = new ArrayList<>();
    final List<ReturnObservation> returnObservations = new ArrayList<>();
    final List<String> processingEffects = new ArrayList<>();
    volatile Function<Map<Integer, String>, String> result = ignored -> "true";
    volatile Predicate<Map<Integer, String>> acceptance = ignored -> true;
    volatile Consumer<Map<Integer, String>> inExecute = ignored -> { };
    volatile Consumer<Map<Integer, String>> afterEntry = ignored -> { };
    volatile Consumer<String> afterReturnAttempt = ignored -> { };
    volatile RuntimeException runtimeFailure;
    volatile Error error;

    /** Captures every function-level return attempt, including an attempted Java-null value. */
    record Attempt(String value) {
    }

    /** Associates an attempted return with an independent argument copy for concurrent-vector attribution. */
    record ReturnObservation(List<Fixtures.Pair> arguments, String value) {
    }

    /** Creates a recorder bound to the exact definition returned to the registry. */
    RecordingFunction(ProcessingFunctionDefinition definition) {
        this.definition = definition;
        this.globalEntries = entries;
    }

    /** Shares a first-action counter across the versions participating in PF-019-02. */
    RecordingFunction(ProcessingFunctionDefinition definition, AtomicInteger globalEntries) {
        this.globalEntries = globalEntries;
        this.definition = definition;
    }

    /** Counts every metadata read to detect accidental discovery through the executable. */
    @Override
    public ProcessingFunctionDefinition getFunctionDefinition() {
        definitionReads.incrementAndGet();
        return definition;
    }

    /** Counts entry before argument access, then records accepted snapshots and return attempts. */
    @Override
    public String execute(Map<Integer, String> parameterSet) {
        globalEntries.incrementAndGet();
        if (globalEntries != entries) {
            entries.incrementAndGet();
        }
        afterEntry.accept(parameterSet);
        List<Fixtures.Pair> observed = parameterSet == null ? null : Fixtures.pairs(parameterSet);
        synchronized (received) {
            received.add(parameterSet);
            observedArguments.add(observed);
        }
        if (parameterSet == null || !acceptance.test(parameterSet)) {
            throw new IllegalArgumentException("Recording fixture rejected arguments");
        }
        acceptedCalls.incrementAndGet();
        synchronized (acceptedArguments) {
            acceptedArguments.add(Fixtures.pairs(parameterSet));
        }
        inExecute.accept(parameterSet);
        synchronized (postHookArguments) {
            postHookArguments.add(Fixtures.pairs(parameterSet));
        }
        if (error != null) {
            throw error;
        }
        if (runtimeFailure != null) {
            throw runtimeFailure;
        }
        String attempted = result.apply(parameterSet);
        synchronized (attemptedReturns) {
            attemptedReturns.add(new Attempt(attempted));
            returnObservations.add(new ReturnObservation(Fixtures.pairs(parameterSet), attempted));
        }
        afterReturnAttempt.accept(attempted);
        return attempted;
    }

    /** Records a business effect independently of the returned representation. */
    void effect(String value) {
        synchronized (processingEffects) {
            processingEffects.add(value);
        }
    }
}
