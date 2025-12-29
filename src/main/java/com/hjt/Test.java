package com.hjt;

import java.util.Map.Entry;
import java.util.Properties;

public class Test {


     public static void main(String arg[]){

         try {
             Properties properties = System.getProperties();
             for(Entry<Object, Object> entrySet: properties.entrySet()){
                 System.out.println(" entrySet = " + entrySet.getKey() + " " + entrySet.getValue() );
             }
         } catch (Exception e){
             System.out.println("e = " + e);
             throw e;
         }

    }



}
