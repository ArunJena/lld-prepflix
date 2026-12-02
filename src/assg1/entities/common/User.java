package assg1.entities.common;

import assg1.enums.common.USER_TYPE;

public class User {
    private String id;
    private String name;
    private USER_TYPE userType;

    public User(String id, String name, USER_TYPE userType) {
        this.id = id;
        this.name = name;
        this.userType = userType;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public USER_TYPE getUserType() {
        return userType;
    }

    public void setUserType(USER_TYPE userType) {
        this.userType = userType;
    }
}
