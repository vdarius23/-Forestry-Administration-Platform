package com.forestapp.assignment3.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LookupItem {

    private final Long id;
    private final String label;
    private final String meta;
}
