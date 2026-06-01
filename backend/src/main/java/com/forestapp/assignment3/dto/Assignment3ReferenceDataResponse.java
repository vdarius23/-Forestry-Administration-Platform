package com.forestapp.assignment3.dto;

import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class Assignment3ReferenceDataResponse {

    private final List<LookupItem> users;
    private final List<LookupItem> forests;
    private final List<LookupItem> stands;
    private final List<LookupItem> requests;
    private final List<String> accessRoles;
    private final List<String> permissions;
    private final List<String> alertStatuses;
    private final List<String> exploitationStatuses;
    private final List<String> workspaceRoles;
}
