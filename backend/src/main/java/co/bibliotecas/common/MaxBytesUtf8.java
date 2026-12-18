package co.bibliotecas.common;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * El texto, codificado en UTF-8, no supera {@link #value()} bytes. {@code null} se considera válido
 * (combínese con {@code @NotBlank}). Se usa para la contraseña: BCrypt solo procesa 72 bytes.
 */
@Documented
@Constraint(validatedBy = MaxBytesUtf8Validator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT })
@Retention(RetentionPolicy.RUNTIME)
public @interface MaxBytesUtf8 {

	int value();

	String message() default "es demasiado larga";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};

}
