package org.uob.a1;

public class Inventory {
    private String[] inventoryArray;
    final int MAX_ITEMS = 10;
    private int pointer = 0;
    private Item[] itemArray;

    public Inventory() {
        this.inventoryArray = new String[MAX_ITEMS];
        this.itemArray = new Item[MAX_ITEMS];
    }

    public void addItem(String item) {
        if (pointer != MAX_ITEMS) {
            this.inventoryArray[this.pointer] = item;
            pointer ++;
        }
    }

    public int hasItem(String item) {
        for (int i = 0; i < this.pointer; i ++) {
            if (this.inventoryArray[i].equals(item)) {
                return i;
            }
        }
        return -1;
    }

    public void removeItem(String item) {
        int i = 0;
        boolean found = false;
        while (i < this.pointer && !found) {
            if (this.inventoryArray[i].equals(item)) {
                this.inventoryArray[i] = null;
                this.itemArray[i] = null;
                found = true;
            }
            i ++;
        }
        this.fillGaps();
    }

    public String displayInventory() {
        String displayString = "";
        for (int i = 0; i < this.pointer; i ++) {
            displayString += (this.inventoryArray[i] + " ");
        }
        return displayString;
    }

    public void addItemClass(String item, Item itemClass) {
        if (pointer != MAX_ITEMS) {
            this.itemArray[this.pointer] = itemClass;
            this.addItem(item);
        }
    }

    public Item getItem(int index) {
        if (index < MAX_ITEMS) {
            return this.itemArray[index];
        }
        else {
            return null;
        }
    }

    public void fillGaps() {
        for (int i = 0; i < this.pointer; i++) {
            if (this.inventoryArray[i] == null) {
                for (int j = i; j < this.pointer; j++) {
                    this.inventoryArray[j] = this.inventoryArray[j+1];
                    this.itemArray[j] = this.itemArray[j+1];
                }
                this.pointer --;
            }
        }
    }

    public boolean hasItemClass(Item item) {
        for (int i = 0; i < this.pointer; i ++) {
            if (this.itemArray[i].equals(item)) {
                return true;
            }
        }
        return false;
    }

}