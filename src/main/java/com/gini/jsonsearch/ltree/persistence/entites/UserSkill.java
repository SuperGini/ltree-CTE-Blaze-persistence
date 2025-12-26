package com.gini.jsonsearch.ltree.persistence.entites;

import com.gini.jsonsearch.ltree.persistence.converter.LevelConverter;
import com.gini.jsonsearch.ltree.persistence.enums.Level;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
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

@Builder
@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class UserSkill {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @EqualsAndHashCode.Include
    private UUID id;

    @Convert(converter = LevelConverter.class)
    private Level level;

    @ManyToOne(fetch = FetchType.LAZY)
    private User2 user2;

    @ManyToOne(fetch = FetchType.LAZY)
    private Skills2 skills2;

}
