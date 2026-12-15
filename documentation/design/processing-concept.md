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

Both mechanisms would use a common ProcessingFunction framework. Each function must also be directly callable from Java and independent of the interpreter.

```java
public interface ProcessingFunction {

    Topic getFunctionName();

    String execute(Map<Integer, String> parameterSet);
}
```

Parameter values and returned information are serialised JSON or XML. Functions receive no explicit Harmonia execution machinery or execution context. CDI could later provide additional services where needed.

## Discoverable invocation contract

A separate definition describes the capability and the information a caller must supply and can expect back.

```java
public class ProcessingFunctionDefinition {

    Topic functionName;
    String description;

    Map<Integer, FunctionParameter> parameters;

    Topic returnStructure;
}

public class FunctionParameter {

    String parameterName;
    Topic parameterConcept;
    Topic parameterStructure;
    boolean mandatory;
}
```

Registration, naming (including how a method name relates to a function Topic), version resolution and failure semantics remain open. Observations about FreeMarker exceptions and Java callbacks will inform those decisions.
