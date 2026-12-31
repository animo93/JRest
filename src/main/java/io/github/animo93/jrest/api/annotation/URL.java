package io.github.animo93.jrest.api.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Supplies the request path at invocation time. Use a single String parameter
 * with an empty {@link REQUEST#endpoint()}. The path may include a query
 * string but cannot override the client's scheme or host.
 *
 * <pre>{@code
 * @REQUEST(endpoint = "", type = HTTP_METHOD.GET)
 * APIResponse<String> get(@URL String path);
 * }</pre>
 */
@Documented
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface URL {
}
