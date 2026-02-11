package com.example.bankcards.dto;

public class CardSearchRequestDto {

    private String last4;
    private CardStatus status;
    private String ownerName;
    private Boolean blockRequested;

    public String getLast4() {
        return last4;
    }

    public void setLast4(String last4) {
        this.last4 = last4;
    }

    public CardStatus getStatus() {
        return status;
    }

    public void setStatus(CardStatus status) {
        this.status = status;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public Boolean getBlockRequested() {
        return blockRequested;
    }

    public void setBlockRequested(Boolean blockRequested) {
        this.blockRequested = blockRequested;
    }
}

