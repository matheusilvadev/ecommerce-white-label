package com.ecommerce.notification.application.port;

import java.util.Map;

public interface TemplateRendererPort {
    String render(String templateName, Map<String, Object> variables);
}
