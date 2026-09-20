package com.utum;

import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;

import com.utum.common.annotation.UseField;
import com.utum.project.controller.UkProjectController;
import com.utum.project.domain.bo.UkProjectQueryBo;
import org.junit.Test;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;

public class JavaType2Interface {

    //    public static void main(String[] args) {


    /**
     * RVO 转为类型和初始对象
     */
    @Test
    public void rvo2Obj() {
        Class<UkProjectQueryBo> RVOClass = UkProjectQueryBo.class;
        Field[] fields = ReflectUtil.getFields(RVOClass);

        System.out.println("export interface " + RVOClass.getSimpleName() + " {");
        Arrays.stream(fields).forEach(field -> {
            System.out.println(field.getName() + "?: " + changeType(field));
        });
        System.out.println("}");

        System.out.println("**************************** OBJECT ***************************-");

        AtomicReference<Boolean> flag = new AtomicReference<>(true);

        System.out.println("const " + toLowerCaseFirstOne(RVOClass.getSimpleName()) + ":" + RVOClass.getSimpleName() +" = {");
        Arrays.stream(fields).forEach(field -> {
            if(flag.get()){
                System.out.println(field.getName() + ": undefined,");
                flag.set(false);
            }else {
                System.out.println(field.getName() + ": undefined,");

            }
        });
        System.out.println("}");
    }

    static String changeType(Field field){

        if(field.getType().equals(Integer.class) || field.getType().equals(BigDecimal.class)){
            return "number";
        }else {
            return "string";
        }

    }

    public static String toLowerCaseFirstOne(String s) {
        if(Character.isLowerCase(s.charAt(0)))
            return s;
        else
            return (new StringBuilder()).append(Character.toLowerCase(s.charAt(0))).append(s.substring(1)).toString();

    }


    /**
     * 替换控制层的类 获取 前端 network 下面的ts信息
     */
//        public static void main(String[] args) {
    @Test
    public void controller2Ts(){
        Class<UkProjectController> controllerClass = UkProjectController.class;
        Method[] methods = ReflectUtil.getMethods(controllerClass);

        RequestMapping constructorAnnotation = controllerClass.getAnnotation(RequestMapping.class);
        String constructorAnnotationValue;
        String[] constructorAnnotationValues = constructorAnnotation.value();
        if(constructorAnnotationValues == null){
            constructorAnnotationValue = "";
        }else {
            constructorAnnotationValue = constructorAnnotationValues[0];
        }

        System.out.println("export default {");
        Arrays.stream(methods).forEach(method -> {

            PostMapping annotation = method.getAnnotation(PostMapping.class);
            String name = method.getName();

            if(annotation == null){

                return;
            }
            Parameter[] parameters = method.getParameters();
            String[] value = annotation.value();
            if(parameters.length == 0){
                System.out.println(name + "(){");
                System.out.println("     return request.post(\""+ constructorAnnotationValue + value[0] +"\")");
                System.out.println("},");
                return;
            }

            String className = parameters[0].getType().getSimpleName();


            System.out.println(name + "(data:" + className + "){");
            System.out.println("     return request.post(\""+ constructorAnnotationValue + value[0] +"\",data)");
            System.out.println("},");

        });

        System.out.println("}");

    }

    /**
     *  RVO 利用UseField注解 生成表单字段对象
     */
//    public static void main(String[] args) {
    @Test
    public void rvo2Fields(){
        Class<UkProjectQueryBo> rvoClass = UkProjectQueryBo.class;

        UseField annotation = rvoClass.getAnnotation(UseField.class);
        String listName = annotation.listName();

        Field[] fields = ReflectUtil.getFields(rvoClass);

        System.out.println( "const " + listName +  "FormFieldList = reactive([");

        Arrays.stream(fields).forEach(field -> {

            UseField fieldAnnotation = field.getAnnotation(UseField.class);

            if(fieldAnnotation == null){
                return;
            }
            String name = field.getName();
            if(!StrUtil.isEmpty(fieldAnnotation.name())){
                name = fieldAnnotation.name();
            }

            String type = fieldAnnotation.type().get();
            String label = fieldAnnotation.value();
            System.out.println("    {");
            System.out.println("        name: \"" + name + "\",");
            System.out.println("        label: \"" + label + "\",");
            System.out.println("        type: \"" + type + "\"");
            System.out.println("    },");

        });
        System.out.println("])");
    }
}
