package org.domain;

public class DistributionListElement {

    private String name;
    private Double amount;

    public DistributionListElement(String name, Double amount){
        this.name = name;
        this.amount = amount;
    }

    public String getName() {
        return name;
    }

    public Double getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return "DistributionListElement{" +
                "name='" + name + '\'' +
                ", amount=" + amount +
                '}';
    }
}
