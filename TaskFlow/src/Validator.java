import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.regex.Pattern;

/** Reusable input-validation helpers. Every method throws ValidationException with a clear message. */
public final class Validator {
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private Validator() { }

    public static String required(String value, String field, int maxLength) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(field + " is required. Please fill it in.");
        }
        String t = value.trim();
        if (t.length() > maxLength) {
            throw new ValidationException(field + " must not be longer than " + maxLength + " characters.");
        }
        return t;
    }

    public static String optional(String value, String field, int maxLength) throws ValidationException {
        String t = value == null ? "" : value.trim();
        if (t.length() > maxLength) {
            throw new ValidationException(field + " must not be longer than " + maxLength + " characters.");
        }
        return t;
    }

    public static LocalDate date(String value, String field) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(field + " is required (format: yyyy-MM-dd).");
        }
        try {
            return LocalDate.parse(value.trim(), FMT);
        } catch (DateTimeParseException e) {
            throw new ValidationException(field + " \"" + value.trim()
                    + "\" is not a valid date. Use the format yyyy-MM-dd, e.g. 2026-12-25.");
        }
    }

    public static String email(String value) throws ValidationException {
        String t = required(value, "Email", 80);
        if (!EMAIL.matcher(t).matches()) {
            throw new ValidationException("\"" + t + "\" is not a valid email address.");
        }
        return t;
    }

    public static String format(LocalDate d) {
        return d == null ? "" : FMT.format(d);
    }
}
