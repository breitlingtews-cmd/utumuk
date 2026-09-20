package com.utum.framework.aspectj;

import com.github.pagehelper.Page;
import com.utum.common.annotation.ExtraField;
import com.utum.common.annotation.Log;
import com.utum.common.constant.HttpStatus;
import com.utum.common.core.domain.ExtraAttribute;
import com.utum.common.core.domain.ExtraAttributeValue;
import com.utum.common.enums.ExtraType;
import com.utum.common.exception.ServiceException;
import com.utum.common.utils.uuid.IdUtils;
import com.utum.framework.mapper.ExtraTableMapper;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

/**
 * @创建时间 : 2024/4/24-19:28
 * @作者 : huangboran
 * @类描述 : 扩展表SQL操作切面
 **/
@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class ExtraTableApect {

    private final ExtraTableMapper extraTableMapper;

    /**
     * 处理请求前执行
     */
    @Before(value = "@annotation(extraField)")
    public void boBefore(JoinPoint joinPoint, ExtraField extraField)
    {

    }

    @Around("@annotation(com.utum.common.annotation.ExtraField)")
    public Object extraTableAround(ProceedingJoinPoint joinPoint) throws Throwable {
        Object exceptionResult = null;
        try {
            log.info("============进入扩展表操作Around切面===========");
            long startTime = System.currentTimeMillis();

            Object result = joinPoint.proceed();
            exceptionResult = result;
            log.info("=========返回值:{}==========",result);

            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;

            log.info("============{}方法执行结束===========",joinPoint.getSignature());
            log.info(joinPoint.getSignature() + " 方法执行耗时： " + executionTime + "ms");

            MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
            Method method = methodSignature.getMethod();
            ExtraField extraField = method.getAnnotation(ExtraField.class);

            if(extraField==null){
                return result;
            }

            ExtraType extraType = extraField.extraType();
            String table = extraField.table();
            String primaryKey = extraField.primaryKey();

            log.info("扩展表{}",table);
            log.info("扩展表操作类型{}",extraType);
            //获取请求参数
            Object[] args = joinPoint.getArgs();
            log.info("请求扩展参数：{}", args);


            switch (extraType){
                case INSERT:
                    handleInsert(table,primaryKey,args,result);
                    break;
                case UPDATE:
                    handleUpdate(table,primaryKey,args,result);
                    break;
                case DELETE:
                    handleDelete(table,primaryKey,args,result);
                    break;
                case QUERY:
                    result = handleQuery(table,primaryKey,args,result);
                    break;
            }
            return result;
        } catch (Exception e){
             e.printStackTrace();
             //扩展表处理失败情况不影响主表操作，不抛出异常
             //throw new ServiceException("扩展表操作失败", HttpStatus.ERROR);
        }
        return exceptionResult;
    }

    /**
     *
     * <p>描述: 处理查询</p>
     * <p>注意: 若依返回数据再去sql查询后会通过类似面向切面编程的方式去给查询查询数据库的结果赋数据总数，如果对这个结果重新处理，再转为一个新list,面向切面查询的数据总数就会丢失，所以要把list过去到的总数取出来再重新赋值给新生成的结果集合。</p>
     * @author huangboran
     * @date 2024-04-24 19:49:48
     * @param table
     * @param primaryKey
     * @param args
     res
     * @return void
     **/
    private Object handleQuery(String table, String primaryKey, Object[] args, Object res) {
        log.info("=================扩展类型：查询================");
        // 如果结果已经是Map类型，则直接处理
        if (res instanceof Map) {
            Map<String, Object> item = (Map<String, Object>) res;
            String id = "";
            // 获取item对象的属性
            if (item.get(primaryKey) instanceof Long) {
                id = String.valueOf(item.get(primaryKey));
            } else {
                id = (String) item.get(primaryKey);
            }
            //查询数据
            String sql = "select a.*,b.name as attributeName from "+table+"_extra_value a left join "+table+"_extra_attribute b on a.attribute_id = b.id where a.data_id = '"+id+"'";
            List<ExtraAttributeValue> values = extraTableMapper.selectExtraAttributeValues(sql);
            handleQueryValues(item, values);
            return item;
        }
        // 若res为List 则利用反射遍历 list中的每个对象
        else if(res instanceof List){
            // 分页插件
            if(res instanceof Page){
                Page<HashMap<String,Object>> page = (Page<HashMap<String,Object>>) res;

                // 泛型对象转hashmap
                List<HashMap<String, Object>> list = convertList((List<?>)page.getResult());
                page.getResult().clear();
                page.getResult().addAll(list);

                // 增加额外属性
                page.getResult().forEach(item->{
                    String id = "";
                    // 获取item对象的属性
                    if(item.get(primaryKey) instanceof Long){
                        id = String.valueOf(item.get(primaryKey));
                    } else {
                        id = (String) item.get(primaryKey);
                    }
                    //查询数据
                    String sql = "select a.*,b.name as attributeName  from "+table+"_extra_value a left join "+table+"_extra_attribute b on a.attribute_id = b.id  where a.data_id =  '"+id+"'";
                    List<ExtraAttributeValue> values = extraTableMapper.selectExtraAttributeValues(sql);
                    handleQueryValues(item,values);
                });
                return page;
            } else {
                // 利用反射对res中的每个对象item 添加name属性并赋值
                List<HashMap<String, Object>> list = convertList((List<?>)res);
                //利用反射对list中的每个对象item 添加name属性并赋值
                list.forEach(item->{
                    // 获取item对象的属性
                    String id = "";
                    // 获取item对象的属性
                    if(item.get(primaryKey) instanceof Long){
                        id = String.valueOf(item.get(primaryKey));
                    } else {
                        id = (String) item.get(primaryKey);
                    }
                    //查询数据
                    String sql = "select a.*,b.name as attributeName  from "+table+"_extra_value a left join "+table+"_extra_attribute b on a.attribute_id = b.id  where a.data_id =  '"+id+"'";
                    List<ExtraAttributeValue> values = extraTableMapper.selectExtraAttributeValues(sql);
                    handleQueryValues(item,values);
                });
                return list;
            }
        }
        else{
            // 单个对象，如果不是Map类型才需要转换
            HashMap<String, Object> object = convertObject(res);
            String id = "";
            // 获取item对象的属性
            if(object.get(primaryKey) instanceof Long){
                id = String.valueOf(object.get(primaryKey));
            } else {
                id = (String) object.get(primaryKey);
            }
            //查询数据
            String sql = "select a.*,b.name as attributeName  from "+table+"_extra_value a left join "+table+"_extra_attribute b on a.attribute_id = b.id  where a.data_id =  '"+id+"'";
            List<ExtraAttributeValue> values = extraTableMapper.selectExtraAttributeValues(sql);
            handleQueryValues(object,values);
            return object;
        }
    }


    /**
     *
     * <p>描述: 处理删除</p>
     * @param table
     * @param primaryKey
     * @param args
     * @param res
     */
    @SneakyThrows
    private void handleDelete(String table, String primaryKey, Object[] args, Object res) {
        log.info("=================扩展类型：删除================");
        String sql = "select * from "+table+"_extra_attribute ";
        String deletesql = "delete from "+table+"_extra_value ";

        List<ExtraAttribute> attrbutes = extraTableMapper.selectExtraTableAttrbutes(sql);
        // 遍历 attrbutes
        if(attrbutes!=null&&attrbutes.size()>0){
            // 利用反射获取 args[0]对象 中的 类型为hashmap的extraParams参数
            //判断args[0] 是否为 Long[]或Long
            if(args[0] instanceof String[]){
                String[] ids = (String[]) args[0];
                //deletesql 批量删除 data_id
                if(ids.length>0){
//                    deletesql += " where data_id in ("+ Arrays.toString(ids).replace("[","").replace("]","")+")";
                    String idsCondition = "";
                    for (int i = 0; i < ids.length; i++) {
                        if (i == ids.length - 1){
                            idsCondition += "'"+ids[i]+"'";
                        }else {
                            idsCondition += "'"+ids[i]+"',";
                        }
                    }
                    deletesql += " where data_id in ("+idsCondition+")";
                    extraTableMapper.deleteExtraTableAttrbuteValues(deletesql);
                }
            }else if(args[0] instanceof String){
                String  id = (String) args[0];
               if(id!=null){
                   deletesql += " where data_id = '"+id+"'";
                   extraTableMapper.deleteExtraTableAttrbuteValues(deletesql);
               }

            }
        }
    }

    /**
     *
     * <p>描述: 处理更新</p>
     * @author huangboran
     * @date 2024-04-24 19:49:48
     * @param table
     * @param primaryKey
     * @param args
     res
     * @return void
     **/
    @SneakyThrows
    private void handleUpdate(String table, String primaryKey, Object[] args, Object res) {
        log.info("=================扩展类型：更新================");
        String sql = "select * from "+table+"_extra_attribute";
        List<ExtraAttribute> attrbutes = extraTableMapper.selectExtraTableAttrbutes(sql);
        List<ExtraAttributeValue> values = new ArrayList<>();
        // 遍历 attrbutes
        String id = "";
        if(attrbutes!=null&&attrbutes.size()>0){
            // 利用反射获取 args[0]对象 中的 类型为hashmap的extraParams参数
            Class<?> clazz = args[0].getClass();
            Field[] fields = clazz.getDeclaredFields();
            // 先获取Id
            for (Field field : fields) {
                field.setAccessible(true);
                if (field.getName().equals(primaryKey)) {
                    if(field.get(args[0]) instanceof Long){
                        id =String.valueOf(field.get(args[0]));
                    } else {
                        id = (String) field.get(args[0]);
                    }
                }
            }
            // 组装额外属性值
            for (Field field : fields) {
                field.setAccessible(true);
                String fieldName = field.getName();
                if(fieldName.equals("extraParams")){
                    //获取extraParams的HashMap
                    HashMap<String,String> extraParams = (HashMap<String, String>) field.get(args[0]);
                    if(extraParams!=null&&extraParams.size()>0){
                        //遍历extraParams
                        for (Map.Entry<String, String> entry : extraParams.entrySet()) {
                            // 获取key
                            ExtraAttributeValue attributeValue = new ExtraAttributeValue();
                            String key = entry.getKey();
                            // 获取value
                            String value = entry.getValue();
                            // 当前表是否包含传入的额外参数、
                            ExtraAttribute extraAttribute = includeExtraParams(attrbutes,key);
                            if(extraAttribute!=null&&value!=null&&!value.equals("null")){
                                attributeValue.setAttributeId(extraAttribute.getId());
                                attributeValue.setDataId(id);
                                attributeValue.setDataValue(value);
                                values.add(attributeValue);
                            }
                        }
                    }
                }


            }
        }

        // 遍历values 拼接插入sql语句
        if(values.size()>0){
            for (ExtraAttributeValue value : values) {
                // 不存在则增加
                String sqlQuery = "select count(*) from "+table+"_extra_value where data_id = '"+value.getDataId()+"' and attribute_id = '"+value.getAttributeId()+"'";
                int  count = extraTableMapper.selectExtraAttributeValueCount(sqlQuery);
                if(count == 0){
                    //拼接插入语句
                    String insertsql = "insert into "+table+"_extra_value (id,data_id,attribute_id,data_value) values ('"+IdUtils.fastSimpleUUID()+"','"+value.getDataId()+"','"+value.getAttributeId()+"','"+value.getDataValue()+"')";
                    extraTableMapper.insertExtraTableAttrbuteValues(insertsql);
                } else {
                    //拼接更新语句 条件加上 dataId和attribiuteId
                    String updatesql = "update "+table+"_extra_value set data_value = '"+value.getDataValue()+"' where data_id = '"+value.getDataId()+"' and attribute_id = '"+value.getAttributeId()+"'";
                    extraTableMapper.updateExtraTableAttrbuteValues(updatesql);
                }

            }

        }
    }

    /**
     *
     * <p>描述: 处理插入</p>
     * @author huangboran
     * @date 2024-04-24 19:49:48
     * @param table
     * @param primaryKey
     * @param args
     res
     * @return void
     **/
    @SneakyThrows
    private void handleInsert(String table, String primaryKey, Object[] args, Object res) {
        log.info("=================扩展类型：插入================");
        String sql = "select * from "+table+"_extra_attribute";
        String insertsql = "insert into "+table+"_extra_value (id,data_id,attribute_id,data_value) values ";
        List<ExtraAttribute> attrbutes = extraTableMapper.selectExtraTableAttrbutes(sql);
        List<ExtraAttributeValue> values = new ArrayList<>();
        // 遍历 attrbutes
        String id = "";
        if(attrbutes!=null&&attrbutes.size()>0){
            // 利用反射获取 args[0]对象 中的 类型为hashmap的extraParams参数
            Class<?> clazz = args[0].getClass();
            Field[] fields = clazz.getDeclaredFields();
            // 先获取Id
            for (Field field : fields) {
                field.setAccessible(true);
                if (field.getName().equals(primaryKey)) {
                    if(field.get(args[0]) instanceof Long){
                        id =String.valueOf(field.get(args[0]));
                    } else {
                        id = (String) field.get(args[0]);
                    }
                }
            }

            for (Field field : fields) {
                field.setAccessible(true);
                String fieldName = field.getName();
                if(fieldName.equals("extraParams")){
                    //获取extraParams的HashMap
                    HashMap<String,String> extraParams = (HashMap<String, String>) field.get(args[0]);
                    if(extraParams!=null&&extraParams.size()>0){
                        //遍历extraParams
                        for (Map.Entry<String, String> entry : extraParams.entrySet()) {
                            // 获取key
                            ExtraAttributeValue attributeValue = new ExtraAttributeValue();
                            String key = entry.getKey();
                            // 获取value
                            String value = entry.getValue();
                            // 当前表是否包含传入的额外参数、
                            ExtraAttribute extraAttribute = includeExtraParams(attrbutes,key);
                            if(extraAttribute!=null&&value!=null&&!value.equals("null")){
                                attributeValue.setAttributeId(extraAttribute.getId());
                                attributeValue.setDataId(id);
                                attributeValue.setDataValue(value);
                                values.add(attributeValue);
                            }
                        }
                    }
                }

            }
        }
        // 遍历values 拼接插入sql语句
        if(values.size()>0){
            for (ExtraAttributeValue value : values) {
                insertsql+="('"+ IdUtils.fastSimpleUUID()+"','"+value.getDataId()+"','"+value.getAttributeId()+"','"+value.getDataValue()+"'),";
            }
            insertsql = insertsql.substring(0,insertsql.length()-1);
            extraTableMapper.insertExtraTableAttrbuteValues(insertsql);
        }
    }

    /**
     *
     * <p>描述: 是否存在额外参数</p>
     * @author huangboran
     * @date 2024-04-25 14:00:39
     * @param attrbutes
     key
     * @return com.utum.common.core.domain.ExtraAttribute
     **/
    private ExtraAttribute includeExtraParams(List<ExtraAttribute> attrbutes, String key) {
        for (ExtraAttribute attrbute : attrbutes) {
            if(attrbute.getName().equals(key)){
                return attrbute;
            }
        }
        return null;
    }

    /**
     *
     * <p>描述: LIST<?> 转List<HashMap></></></p>
     * @author huangboran
     * @date 2024-04-25 16:18:52
     * @param objectList
     * @return java.util.List<java.util.HashMap<java.lang.String,java.lang.Object>>
     **/
    private  List<HashMap<String, Object>> convertList(List<?> objectList) {
        List<HashMap<String, Object>> hashMapList = new ArrayList<>();
        for (Object obj : objectList) {
            HashMap<String, Object> hashMap = new HashMap<>();
            Class<?> clazz = obj.getClass();
            Field[] fields = clazz.getDeclaredFields();
            for (Field field : fields) {
                field.setAccessible(true);
                String fieldName = field.getName();
                try {
                    Object fieldValue = field.get(obj);
                    hashMap.put(fieldName, fieldValue);
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
            }
            hashMapList.add(hashMap);
        }
        return hashMapList;
    }

    /**
     *
     * <p>描述: 对象转HashMap</></></p>
     * @author huangboran
     * @date 2024-04-25 16:18:52
     * @param obj
     * @return java.util.HashMap<java.lang.String,java.lang.Object>
     **/
    private  HashMap<String, Object> convertObject(Object obj) {
            HashMap<String, Object> hashMap = new HashMap<>();
            Class<?> clazz = obj.getClass();
            Field[] fields = clazz.getDeclaredFields();
            for (Field field : fields) {
                field.setAccessible(true);
                String fieldName = field.getName();
                try {
                    Object fieldValue = field.get(obj);
                    hashMap.put(fieldName, fieldValue);
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
            }
            return hashMap;

    }

    /**
     *
     * <p>描述: 扩展数据行列化</p>
     * @author huangboran
     * @date 2024-04-25 16:10:49
     * @param item
    values
     * @return void
     **/
    private void handleQueryValues(Map<String, Object> item, List<ExtraAttributeValue> values) {
        //遍历values 将values中的name加入item
        values.forEach(value->{
            item.put(value.getAttributeName(), value.getDataValue());
        });
    }
}
