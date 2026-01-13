# OpenSearch Cleanup Process Design Document

## 1. Introduction

This document outlines the design and implementation of an automated process to clean up OpenSearch indices in the Symphony system. The primary goal is to manage disk usage efficiently by removing old indices and ensuring system stability.

## 2. Requirements

2.1. Functional Requirements:
- Automatically delete old Jaeger indices based on a configurable retention period.
- Monitor disk usage across OpenSearch nodes.
- Delete oldest indices when disk usage exceeds a specified threshold.
- Support both single-node and multi-node OpenSearch clusters.
- Provide detailed logging for auditing and troubleshooting.

2.2. Non-Functional Requirements:
- Run as a scheduled job in Kubernetes.
- Minimize impact on OpenSearch performance during cleanup.
- Ensure script reliability and error handling.
- Facilitate easy troubleshooting through accessible logs.

## 3. System Architecture

The cleanup process will be implemented as a Kubernetes CronJob, running at scheduled intervals. It will interact with the OpenSearch cluster to perform the necessary cleanup operations.

### 3.1. Components

1. Kubernetes CronJob: Schedules and manages the execution of the cleanup script.
2. Cleanup Script: A Bash script that performs the actual cleanup operations.
3. OpenSearch Cluster: The target system where indices are stored and managed.
4. ConfigMaps and Secrets: Store configuration and sensitive information.

### 3.2. Workflow

1. The CronJob triggers at scheduled intervals.
2. The cleanup script is executed within a container.
3. The script connects to OpenSearch and retrieves necessary information.
4. Old Jaeger indices are identified and deleted.
5. Disk usage is checked against the threshold.
6. If threshold is exceeded, oldest indices are deleted until usage is below threshold.
7. Logs are generated and captured by Kubernetes.

## 4. Detailed Design

### 4.1. Cleanup Script

The cleanup script (`opensearch_cleanup.sh`) will be the core component responsible for performing the cleanup operations. Key functions include:

- `get_high_watermark()`: Retrieve the high watermark configuration from OpenSearch.
- `get_indices()`: Fetch information about all indices and their shards.
- `select_indices_by_prefix_and_days()`: Select Jaeger indices older than the retention period.
- `select_indices()`: Select oldest indices for deletion when disk usage is high.
- `delete_indices()`: Perform the actual deletion of selected indices.
- `check_node_capacity()`: Monitor disk usage and trigger cleanup if necessary.

### 4.2. Kubernetes Resources

#### 4.2.1. CronJob Specification

```yaml
apiVersion: batch/v1
kind: CronJob
metadata:
  name: opensearch-cleanup-cronjob
  namespace: {{ .Values.namespace }}
spec:
  schedule: {{ .Values.opensearch.cleanup_schedule }}
  concurrencyPolicy: Forbid
  jobTemplate:
    spec:
      template:
        spec:
          containers:
            - name: sym-opensearch-cleanup
              image: {{ .Values.image.repository }}:{{ .Values.image.tag }}
              # ... (command, args, env, etc.)
```

#### 4.2.2. ConfigMap

```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: storage-cleanup-config
data:
  opensearch_disk_threshold: {{ .Values.opensearch.sym_cleanup_threshold }}
  jaeger_index_retaintion_days: {{ .Values.opensearch.jaeger_index_retaintion_days }}
  list_of_jaeger_alias: {{ .Values.opensearch.list_of_jaeger_alias }}
```

### 4.3. Logging and Monitoring

- The script will log all significant operations with timestamps.
- Logs will be directed to stdout/stderr for capture by Kubernetes.
- Kubernetes log retention policies will be configured to retain an appropriate history of job executions.

## 5. Security Considerations

- The script will use credentials stored in Kubernetes Secrets to authenticate with OpenSearch.
- HTTPS will be used for all communications with OpenSearch.
- The cleanup process will run with minimal required permissions in the Kubernetes cluster.

## 6. Performance Considerations

- The cleanup process will be scheduled during off-peak hours to minimize impact on system performance.
- Index deletion operations will be performed sequentially to avoid overwhelming the OpenSearch cluster.

## 7. Testing Strategy

- Unit tests will be developed for individual functions in the cleanup script.
- Integration tests will verify the script's interaction with OpenSearch.
- End-to-end tests will be performed in a staging environment to ensure the CronJob functions correctly.

## 8. Deployment and Operations

- The cleanup solution will be packaged as part of the Symphony Helm chart.
- Operations team will be provided with documentation on monitoring the cleanup process and troubleshooting common issues.
- A runbook will be created for manual execution of the cleanup process if needed.

## 9. Future Enhancements

- Implement more granular control over which indices are eligible for deletion.
- Add support for cleanup of other types of indices beyond Jaeger.
- Develop a dashboard for visualizing the cleanup process and its impact on disk usage over time.

## 10. Conclusion

This design provides a robust and automated solution for managing OpenSearch indices in the Symphony system. By implementing this cleanup process, we ensure efficient use of storage resources and maintain system stability.
