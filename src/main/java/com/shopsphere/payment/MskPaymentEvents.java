package com.shopsphere.payment;

import com.amazonaws.services.schemaregistry.serializers.avro.AWSKafkaAvroSerializer;
import com.amazonaws.services.schemaregistry.utils.AWSSchemaRegistryConstants;
import java.util.Properties;
import org.apache.avro.Schema;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericRecord;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "shopsphere.kafka.enabled", havingValue = "true")
class MskPaymentEvents implements PaymentEvents {
    private static final String SCHEMA = """
            {"type":"record","name":"PaymentEvent","namespace":"com.shopsphere.payment.avro","fields":[
              {"name":"paymentId","type":"string"},{"name":"orderId","type":"string"},{"name":"status","type":"string"}]}
            """;
    private final KafkaProducer<String, GenericRecord> producer;
    private final String topic;
    private final Schema schema = new Schema.Parser().parse(SCHEMA);

    MskPaymentEvents(@Value("${shopsphere.kafka.bootstrap}") String bootstrap,
                     @Value("${shopsphere.kafka.registry}") String registry,
                     @Value("${shopsphere.kafka.region}") String region,
                     @Value("${shopsphere.kafka.topic}") String topic) {
        this.topic = topic;
        Properties properties = new Properties();
        properties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
        properties.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        properties.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, AWSKafkaAvroSerializer.class.getName());
        properties.put("security.protocol", "SASL_SSL");
        properties.put("sasl.mechanism", "AWS_MSK_IAM");
        properties.put("sasl.jaas.config", "software.amazon.msk.auth.iam.IAMLoginModule required;");
        properties.put("sasl.client.callback.handler.class", "software.amazon.msk.auth.iam.IAMClientCallbackHandler");
        properties.put(AWSSchemaRegistryConstants.AWS_REGION, region);
        properties.put(AWSSchemaRegistryConstants.REGISTRY_NAME, registry);
        properties.put(AWSSchemaRegistryConstants.DATA_FORMAT, "AVRO");
        properties.put(AWSSchemaRegistryConstants.SCHEMA_AUTO_REGISTRATION_SETTING, "false");
        this.producer = new KafkaProducer<>(properties);
    }

    @Override
    public void publish(Payment payment) {
        GenericRecord record = new GenericData.Record(schema);
        record.put("paymentId", payment.getId());
        record.put("orderId", payment.getOrderId());
        record.put("status", payment.getStatus());
        producer.send(new ProducerRecord<>(topic, payment.getId(), record));
    }
}
