package org.jeecg.modules.util;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;
import com.baomidou.mybatisplus.extension.service.IService;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

@Component
public class ServiceImplUtil implements ApplicationContextAware {

    private static ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        ServiceImplUtil.applicationContext = applicationContext;
    }

    /**
     * 根据实体类的 Class 获取对应的 ServiceImpl 实例
     * @param entityClass 实体类的 Class 对象
     * @param <T> 实体类的类型
     * @return 对应的 ServiceImpl 实例
     */
    /**
     * 通过实体类的 Class 对象获取对应的 IService 实现类实例
     * @param entityClass 实体类的 Class 对象
     * @param <T> 实体类的类型
     * @return 对应的 IService 实现类实例，如果未找到则返回 null
     */
    public static <T> IService<T> getServiceImplByEntityClass(Class<T> entityClass) {
        // 获取所有实现了 IService 接口的 Bean 的名称
        String[] beanNames = applicationContext.getBeanNamesForType(IService.class);
        // 遍历所有实现了 IService 接口的 Bean 的名称
        for (String beanName : beanNames) {
            // 根据 Bean 名称从 ApplicationContext 中获取对应的 Bean 实例
            Object bean = applicationContext.getBean(beanName);
            // 调用检查方法判断是否继承了 ServiceImpl 并且有 entityClass 泛型
            boolean b = checkClassInheritanceAndGeneric(bean.getClass(), ServiceImpl.class, entityClass);
            if (b){
                return (IService<T>) bean;
            }
        }
        // 如果未找到对应的 IService 实现类实例，则返回 null
        return null;
    }


    /**
     * 检查目标类是否继承自指定的父类，并且父类带有指定的泛型类型
     * @param targetClass 目标类，即要检查的类
     * @param superClass 要检查的目标类所继承的父类
     * @param genericClass 要检查的父类所带有的泛型类型
     * @return 如果目标类继承自指定父类且父类带有指定泛型类型，返回 true；否则返回 false
     */
    public static boolean checkClassInheritanceAndGeneric(Class<?> targetClass, Class<?> superClass, Class<?> genericClass) {
        // 检查目标类是否继承自指定的父类
        // isAssignableFrom 方法用于判断一个类是否可以赋值给另一个类，若 targetClass 是 superClass 的子类，则返回 true
        if (!superClass.isAssignableFrom(targetClass)) {
            return false;
        }

        // 获取目标类的直接父类的类型，包括泛型信息
        // getGenericSuperclass 方法返回表示此 Class 所表示的实体（类、接口、基本类型或 void）的直接超类的 Type
        superClass = targetClass.getSuperclass();
        Type genericSuperclass = superClass.getGenericSuperclass();
        // 判断直接父类是否是参数化类型（即带有泛型的类）
        if (genericSuperclass instanceof ParameterizedType) {
            // 将直接父类类型转换为参数化类型
            ParameterizedType parameterizedType = (ParameterizedType) genericSuperclass;
            // 获取参数化类型的实际泛型参数数组
            // getActualTypeArguments 方法返回表示此类型实际类型参数的 Type 对象的数组
            Type[] actualTypeArguments = parameterizedType.getActualTypeArguments();
            // 遍历泛型参数数组
            for (Type type : actualTypeArguments) {
                // 判断泛型参数是否为 Class 类型
                if (type instanceof Class && ((Class<?>) type).equals(genericClass)) {
                    // 若泛型参数与指定的泛型类相等，则返回 true
                    return true;
                }
            }
        }
        // 若不满足上述条件，则返回 false
        return false;
    }


}
