package com.pagepulse.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.regex.Pattern;

public class UrlValidator implements ConstraintValidator<ValidUrl, String> {

    private static final Pattern PRIVATE_IP_PATTERN = Pattern.compile(
            "(^127\\.)|" +
            "(^10\\.)|" +
            "(^172\\.1[6-9]\\.)|(^172\\.2[0-9]\\.)|(^172\\.3[0-1]\\.)|" +
            "(^192\\.168\\.)|" +
            "(^localhost$)|" +
            "(^\\[::1\\]$)"
    );

    @Override
    public boolean isValid(String urlString, ConstraintValidatorContext context) {
        if (urlString == null || urlString.isBlank()) {
            return false;
        }

        try {
            URI uri = new URI(urlString);
            String scheme = uri.getScheme();
            String host = uri.getHost();

            if (scheme == null || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
                return false;
            }

            if (host == null || host.isBlank()) {
                return false;
            }

            if (PRIVATE_IP_PATTERN.matcher(host).find()) {
                return false;
            }

            return true;
        } catch (URISyntaxException e) {
            return false;
        }
    }
}
