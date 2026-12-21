package com.wms.business.operations;

final class OperationValues {
    private OperationValues() {}

    static String required(String value,String label,int maximum) {
        if(value==null||value.isBlank()||value.trim().length()>maximum) {
            throw new IllegalArgumentException(label+" is required (maximum "+maximum+" characters)");
        }
        return value.trim();
    }
}
