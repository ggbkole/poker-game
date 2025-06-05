package org.jeecg.modules.GisSystem.service.impl;

import org.jeecg.config.RestTemplateConfig;
import org.jeecg.modules.GisSystem.entity.GeoJson;
import org.jeecg.modules.GisSystem.entity.GisQuery;
import org.jeecg.modules.GisSystem.service.IGisQueryService;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.beans.PropertyDescriptor;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;

/**
 * @author 13603
 */
@Service
public class GisQueryServiceImpl implements IGisQueryService {

    private RestTemplate restTemplate;

    @Override
    public <T> T query(String url, GisQuery query, Class<T> clazz) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, Object> map= convertUsingBeanUtils(query);
        HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(map,headers);
        if (this.restTemplate==null){
            try {
                this.restTemplate = new RestTemplate(RestTemplateConfig.generateHttpRequestFactory());
            } catch (NoSuchAlgorithmException | KeyManagementException | KeyStoreException e) {
                throw new RuntimeException(e);
            }
        }
        ResponseEntity<T> response = this.restTemplate.exchange(url, HttpMethod.POST, request, clazz);
        return response.getBody();
    }

    private MultiValueMap<String, Object> convertUsingBeanUtils(Object obj) {
        MultiValueMap<String, Object> map = new LinkedMultiValueMap<>();
        if (obj == null) {
            return map;
        }
        BeanWrapper beanWrapper = new BeanWrapperImpl(obj);
        for (PropertyDescriptor descriptor : beanWrapper.getPropertyDescriptors()) {
            String name = descriptor.getName();
            if (!"class".equals(name)) {
                Object value = beanWrapper.getPropertyValue(name);
                if (value != null) {
                    map.add(name, value);
                }
            }
        }
        return map;
    }
}
