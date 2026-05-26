package com.dailyflow.boot.web;

import com.dailyflow.api.dto.RoleResponse;
import com.dailyflow.core.domain.RoleInfo;
import com.dailyflow.engine.template.TemplateCatalog;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/roles")
public class RoleController {

    private final TemplateCatalog templateCatalog;

    public RoleController(TemplateCatalog templateCatalog) {
        this.templateCatalog = templateCatalog;
    }

    @GetMapping
    public List<RoleResponse> listRoles() {
        return templateCatalog.listRoles().stream()
                .map(this::toResponse)
                .toList();
    }

    private RoleResponse toResponse(RoleInfo info) {
        return new RoleResponse(info.code(), info.label(), info.defaultTemplateId());
    }
}
