package com.example.home_automation.entity;

public class RecyclerViewInfo_Database {
    //第一列表头
    private String sheetRow1;//id
    //第二列表头
    private String sheetRow2;//temperature
    //第三列表头
    private String sheetRow3;//light_data
    //第四列表头
    private String sheetRow4;//state
    private String sheetRow5;//sport

    public RecyclerViewInfo_Database(String sheetRow1, String sheetRow2, String sheetRow3, String sheetRow4, String sheetRow5) {
        this.sheetRow1 = sheetRow1;
        this.sheetRow2 = sheetRow2;
        this.sheetRow3 = sheetRow3;
        this.sheetRow4 = sheetRow4;
        this.sheetRow5 = sheetRow5;
    }

    public String getSheetRow1() {
        return sheetRow1;
    }

    public void setSheetRow1(String sheetRow1) {
        this.sheetRow1 = sheetRow1;
    }

    public String getSheetRow2() {
        return sheetRow2;
    }

    public void setSheetRow2(String sheetRow2) {
        this.sheetRow2 = sheetRow2;
    }

    public String getSheetRow3() {
        return sheetRow3;
    }

    public void setSheetRow3(String sheetRow3) {
        this.sheetRow3 = sheetRow3;
    }

    public String getSheetRow4() {
        return sheetRow4;
    }

    public void setSheetRow4(String sheetRow4) {
        this.sheetRow4 = sheetRow4;
    }

    public String getSheetRow5() {
        return sheetRow5;
    }

    public void setSheetRow5(String sheetRow5) {
        this.sheetRow5 = sheetRow5;
    }
}
