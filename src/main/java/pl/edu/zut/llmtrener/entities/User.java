package pl.edu.zut.llmtrener.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
public class User {
    @Id
    @GeneratedValue
    private Long id;

    String name;
    String email;
    String password;
    String gender;
    int age;
    int height;
    int weight;

    //for data init
    public User(long id, String name, String email, String password, String gender, int age, int height, int weight) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.gender = gender;
        this.age = age;
        this.height = height;
        this.weight = weight;
    }

    public User() {}
}
