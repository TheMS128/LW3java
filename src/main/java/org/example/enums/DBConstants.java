package org.example.enums;

import lombok.Getter;

@Getter
public enum DBConstants {

    URL("jdbc:mysql://localhost:3306/myapp_db"),
    USER("root"),
    PASSWORD("1234");

    final String value;

    DBConstants(String value) {
        this.value = value;
    }
}
