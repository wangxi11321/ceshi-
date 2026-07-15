package com.medical.record.utils;

public class StrUtils {

    public static  String removeBeforeKeywords(String text,String... keywords){
        String result=text;
        for (String keyword : keywords) {
            result=remove3CharsBeforeKeywords(result,keyword);
        }
        return result;
    }

    public static String remove3CharsBeforeKeywords(String text,String keyword){
        if(text==null||keyword==null||keyword.isEmpty()){
            return text;
        }
        int index=text.indexOf(keyword);
        if(index==-1||index<3){
            return text;
        }
        String before=text.substring(0,index-3);
        String after=text.substring(index);
        return before+after;
    }
    public static String removeFourChineseCharsAfterKeyword(String text, String keyword) {
        if (text == null || keyword == null || keyword.isEmpty()) {
            return text;
        }

        int index = text.indexOf(keyword);
        if (index == -1) return text;

        int afterStart = index + keyword.length();
        if (afterStart + 4 > text.length()) {
            // 后面不足4个字符，可选择不删或全删；这里选择不删
            return text;
        }

        return text.substring(0, afterStart) + text.substring(afterStart + 4);
    }
}
