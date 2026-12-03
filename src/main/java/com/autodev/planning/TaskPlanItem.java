package com.autodev.planning;import java.util.List;public record TaskPlanItem(String taskId,String title,int priority,List<String> prerequisites,int order){}
