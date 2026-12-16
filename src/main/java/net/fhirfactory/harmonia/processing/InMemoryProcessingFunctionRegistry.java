package net.fhirfactory.harmonia.processing;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory registry retaining each executable with its validated definition. Completed registrations may be safely
 * published for concurrent resolution and discovery; the implementation does not define a concurrent-registration
 * policy, and registered functions must keep their identity and definition stable.
 */
public final class InMemoryProcessingFunctionRegistry implements ProcessingFunctionRegistry {

    /** The implementation and immutable contract published together for one exact Topic. */
    private record Registration(ProcessingFunction function, ProcessingFunctionDefinition definition) {
    }

    /** Concurrent publication store for completed registrations and lock-free exact lookup. */
    private final Map<Topic, Registration> registrations = new ConcurrentHashMap<>();

    /** {@inheritDoc} */
    @Override
    public void register(ProcessingFunction function) {
        if (function == null) {
            throw new FunctionValidationException("Cannot register a null processing function");
        }
        ProcessingFunctionDefinition definition;
        try {
            definition = function.getFunctionDefinition();
        } catch (RuntimeException exception) {
            throw new FunctionValidationException("Processing function has invalid identity or definition", exception);
        }
        Topic definitionName = definition == null ? null : definition.functionName();
        Topic functionName;
        try {
            functionName = function.getFunctionName();
        } catch (RuntimeException exception) {
            throw new FunctionValidationException(identityContext(definitionName)
                    + " cannot read the implementation identity", exception);
        }
        if (definition == null) {
            throw new FunctionValidationException(identityContext(functionName)
                    + " has no definition");
        }
        if (definitionName == null || functionName == null || !definitionName.equals(functionName)) {
            String disagreement = "definition Topic " + topicText(definitionName)
                    + " disagrees with implementation Topic " + topicText(functionName);
            throw new FunctionValidationException("Processing function " + disagreement);
        }
        Registration registration = new Registration(function, definition);
        if (registrations.putIfAbsent(definitionName, registration) != null) {
            throw new FunctionValidationException("Function '" + definitionName.value() + "' is already registered");
        }
    }

    /** Formats a known Topic without incorporating exception or payload text. */
    private String identityContext(Topic name) {
        return name == null ? "Processing function" : "Processing function '" + name.value() + "'";
    }

    /** Formats a possibly absent identity for an explicit disagreement diagnostic. */
    private String topicText(Topic name) {
        return name == null ? "<missing>" : "'" + name.value() + "'";
    }

    /** {@inheritDoc} */
    @Override
    public ProcessingFunction resolve(Topic functionName) {
        return registration(functionName).function();
    }

    /** {@inheritDoc} */
    @Override
    public ProcessingFunctionDefinition getDefinition(Topic functionName) {
        return registration(functionName).definition();
    }

    /** {@inheritDoc} */
    @Override
    public Set<Topic> getRegisteredFunctionNames() {
        return Set.copyOf(registrations.keySet());
    }

    /** Resolves one exact registered Topic or fails without changing registry state. */
    private Registration registration(Topic functionName) {
        if (functionName == null) {
            throw new FunctionResolutionException("Cannot resolve a null function Topic");
        }
        Registration registration = registrations.get(functionName);
        if (registration == null) {
            throw new FunctionResolutionException("Function '" + functionName.value() + "' is not registered");
        }
        return registration;
    }
}