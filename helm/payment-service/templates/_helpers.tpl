{{- define "app.name" -}}
{{- .Chart.Name }}
{{- end }}

{{- define "app.runtimeEnv" -}}
- name: SERVER_PORT
  value: "8005"
- name: AWS_REGION
  value: {{ .Values.awsRegion | default "us-east-1" | quote }}
- name: DB_HOST
  valueFrom:
    secretKeyRef:
      name: payment-db
      key: host
- name: DB_PORT
  valueFrom:
    secretKeyRef:
      name: payment-db
      key: port
- name: DB_USER
  valueFrom:
    secretKeyRef:
      name: payment-db
      key: username
- name: DB_PASSWORD
  valueFrom:
    secretKeyRef:
      name: payment-db
      key: password
- name: DB_NAME
  valueFrom:
    secretKeyRef:
      name: payment-db
      key: dbname
- name: KAFKA_ENABLED
  value: "true"
- name: KAFKA_BOOTSTRAP
  valueFrom:
    secretKeyRef:
      name: kafka
      key: bootstrap
- name: GLUE_REGISTRY
  valueFrom:
    secretKeyRef:
      name: kafka
      key: registry

- name: OTEL_SERVICE_NAME
  value: {{ .Chart.Name | quote }}
- name: OTEL_EXPORTER_OTLP_ENDPOINT
  value: http://adot-collector.kube-system.svc.cluster.local:4318
- name: OTEL_EXPORTER_OTLP_PROTOCOL
  value: http/protobuf
- name: OTEL_TRACES_EXPORTER
  value: otlp
- name: OTEL_METRICS_EXPORTER
  value: none
- name: OTEL_LOGS_EXPORTER
  value: none
- name: OTEL_PROPAGATORS
  value: tracecontext,baggage

{{- end }}
