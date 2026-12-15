package net.fhirfactory.harmonia.freemarker.fundamentals;

import freemarker.template.Configuration;
import freemarker.template.TemplateExceptionHandler;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Creates the FreeMarker {@link Configuration} baseline required by step 2 of the Increment 001 Test Plan.
 *
 * <p>This is deliberately a single visible factory method, not an interpreter facade. Every test still calls the
 * native {@code new Template(...)} and {@code Template.process(...)} APIs itself. TF-001-01 inspects every
 * setting produced here, so all other vectors run against verified configuration.</p>
 */
final class BaselineConfiguration {

    private BaselineConfiguration() {
    }

    /**
     * Creates a new, fully configured, not yet shared FreeMarker configuration.
     *
     * <ul>
     *     <li>{@code VERSION_2_3_35} pins the "incompatible improvements" level, so behaviour does not drift when
     *     the jar is upgraded. It also selects {@code DefaultObjectWrapper} as the default object wrapper.</li>
     *     <li>The UTF-8 default encoding only governs byte sources such as template files. Templates built from a
     *     Java {@code String} already contain characters.</li>
     *     <li>{@code Locale.ROOT} keeps number and date formatting independent of the host locale.</li>
     *     <li>{@code RETHROW_HANDLER} turns every processing error into an exception thrown to the caller, instead
     *     of printing diagnostics into the output.</li>
     *     <li>{@code logTemplateExceptions=false} keeps FreeMarker from logging failures that tests assert directly.</li>
     *     <li>{@code wrapUncheckedExceptions=true} wraps unchecked exceptions thrown by Java callbacks in a
     *     {@code TemplateException} that carries template location.</li>
     * </ul>
     *
     * <p>Classic compatibility keeps its default value of off. The caller must finish any further settings before
     * sharing the instance between threads.</p>
     *
     * @return a new configuration instance owned by the caller
     */
    static Configuration create() {
        Configuration configuration = new Configuration(Configuration.VERSION_2_3_35);
        configuration.setDefaultEncoding(StandardCharsets.UTF_8.name());
        configuration.setLocale(Locale.ROOT);
        configuration.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
        configuration.setLogTemplateExceptions(false);
        configuration.setWrapUncheckedExceptions(true);
        return configuration;
    }
}
