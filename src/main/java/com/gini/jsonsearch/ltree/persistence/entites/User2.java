package com.gini.jsonsearch.ltree.persistence.entites;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;



//https://gbif.blogspot.com/2012/06/taxonomic-trees-in-postgresql.html
//https://www.ackee.agency/blog/hierarchical-models-in-postgresql
@Builder
@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class User2 {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @EqualsAndHashCode.Include
    private UUID id;
    private String firstName;
    private String lastName;
    private boolean readyToWork;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "user2", cascade = CascadeType.ALL)
    private List<Address2> addresses = new ArrayList<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "user2", cascade = CascadeType.PERSIST)
    private List<UserSkill> skills = new ArrayList<>();


}
