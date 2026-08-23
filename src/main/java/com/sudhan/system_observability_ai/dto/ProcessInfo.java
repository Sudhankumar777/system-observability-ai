package com.sudhan.system_observability_ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProcessInfo {
    private int pid;
    private String name;
    private double cpuPercent;
    private long ramMb;
    private int threadCount;
}