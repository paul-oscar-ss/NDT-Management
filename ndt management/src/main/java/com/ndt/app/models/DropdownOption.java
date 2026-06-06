package com.ndt.app.models;

import jakarta.persistence.*;

@Entity
@Table(name = "dropdown_options")
public class DropdownOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String category; // COMPONENT, ITEM_NAME, INSPECTION_STAGE

    @Column(name = "option_value", nullable = false)
    private String value;

    @Column(name = "parent_component")
    private String parentComponent; // Reference to the Component value if category is ITEM_NAME or INSPECTION_STAGE

    public DropdownOption() {}

    public DropdownOption(String category, String value, String parentComponent) {
        this.category = category;
        this.value = value;
        this.parentComponent = parentComponent;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    public String getParentComponent() { return parentComponent; }
    public void setParentComponent(String parentComponent) { this.parentComponent = parentComponent; }
}
