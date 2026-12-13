package com.axsos.faheem.resolvers;

import java.util.Map;

import jakarta.servlet.RequestDispatcher;

import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.webmvc.error.DefaultErrorAttributes;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.WebRequest;

import com.axsos.faheem.services.AdminErrorService;

@Component
public class AdminErrorAttributes extends DefaultErrorAttributes {
    private static final String REFERENCE = AdminErrorAttributes.class.getName() + ".reference";
    private final AdminErrorService errors;

    public AdminErrorAttributes(AdminErrorService errors) {
        this.errors = errors;
    }

    @Override
    public Map<String, Object> getErrorAttributes(WebRequest request, ErrorAttributeOptions options) {
        var attributes = super.getErrorAttributes(request, options);
        int scope = RequestAttributes.SCOPE_REQUEST;
        if (request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE, scope) instanceof Integer status
                && status >= 500 && status < 600) {
            Object reference = request.getAttribute(REFERENCE, scope);
            if (reference == null) {
                reference = errors.record(status, "Web request", getError(request));
                request.setAttribute(REFERENCE, reference, scope);
            }
            attributes.put("reference", reference);
        }
        return attributes;
    }
}
