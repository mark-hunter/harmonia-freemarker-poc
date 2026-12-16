# Externally defined processing logic

Harmonia is investigating whether conventional Ergon and Digital Twin Behaviour implementations can execute externally defined logic. The host would retain responsibility for execution. Two candidate specialisations of `ActionBody` describe how the logic could be supplied.

These sketches express intent only. Increment 001 investigates the interpreter directly and implements none of these types.

## Sequential processing

A sequence specifies which operations to invoke and with which arguments.

```java
public class SequentialActionBody extends ActionBody {

    Map<Integer, MethodInvocation> processingSequence;
}

public class MethodInvocation {

    String methodName;
    Map<Integer, String> parameterSet;
}
```

Integer keys explicitly order steps and positional arguments. The caller must use those keys to determine order. Map iteration order must never determine invocation or argument order.

## Interpreted processing

An interpreter selected by language would evaluate the supplied logic, allowing the logic itself to determine which operations run.

```java
public class InterpretedActionBody extends ActionBody {

    Topic language;
    String processingLogic;
}
```

FreeMarker is one candidate. Its suitability remains open and a negative assessment is acceptable.

## Common callable capability

The [Increment 002 foundation](processing-function-foundation.md) defines the common Java contract for both candidate mechanisms. Each ProcessingFunction supplies its immutable definition. Its default name comes from that definition. The registry retains the validated definition at registration and resolves exact Topics. Identity and definition must remain stable while registered. Distinct version Topics can coexist. Any future mapping from a method name to a Topic remains open.

The invoker takes an independent immutable snapshot in ascending numerical position order, validates positions and declared JSON or XML syntax, passes that same snapshot to the function and checks the required serialised result. XML must be namespace-aware and free of DOCTYPE declarations. Functions decide information semantics. Failure classification follows the invocation phase. A nested resolution or validation exception thrown during execution counts as an execution failure to the outer invoker. Completed effects may survive failure. Java callers can also call execute directly and assume responsibility for validation.

The [Test Plan](../test-plans/002-processing-function-foundation.md) covers this foundation in isolation. Neither candidate ActionBody, method invocation mapping, interpreter adaptation nor service integration is part of Increment 002.
