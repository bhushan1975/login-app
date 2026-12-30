package com.example.login;

import jakarta.annotation.PostConstruct;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.PutItemEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.dynamodb.model.ResourceInUseException;

@Repository
public class UserRepository {
    private final DynamoDbTable<User> table;
    private final boolean autoCreate;

    public UserRepository(DynamoDbEnhancedClient client,
                          @Value("${app.table.name}") String name,
                          @Value("${app.table.auto-create}") boolean autoCreate) {
        this.table = client.table(name, TableSchema.fromBean(User.class));
        this.autoCreate = autoCreate;
    }

    @PostConstruct
    void createTableIfRequested() {
        if (!autoCreate) return;
        try {
            table.createTable();
        } catch (ResourceInUseException alreadyExists) {
            // nothing to do
        }
    }

    public Optional<User> find(String username) {
        return Optional.ofNullable(table.getItem(Key.builder().partitionValue(username).build()));
    }

    /** Returns false if the username is already taken (atomic check). */
    public boolean createIfAbsent(User user) {
        var request = PutItemEnhancedRequest.builder(User.class)
                .item(user)
                .conditionExpression(Expression.builder()
                        .expression("attribute_not_exists(username)").build())
                .build();
        try {
            table.putItem(request);
            return true;
        } catch (ConditionalCheckFailedException taken) {
            return false;
        }
    }
}
