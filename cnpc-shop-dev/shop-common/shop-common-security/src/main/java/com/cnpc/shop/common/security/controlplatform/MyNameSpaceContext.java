package com.cnpc.shop.common.security.controlplatform;

import javax.xml.namespace.NamespaceContext;
import java.util.Iterator;

/**
 * @author shichaochao
 * ClassName:MyNameSpaceContext.java
 * date:2022-11-08 17:02
 * Description: xml命名空间
 */
public class MyNameSpaceContext implements NamespaceContext {
    @Override
    public String getNamespaceURI(String prefix) {
        return "http://tempuri.org/";
    }

    @Override
    public String getPrefix(String namespaceURI) {
        return "xml";
    }

    @Override
    public Iterator getPrefixes(String namespaceURI) {
        return null;
    }
}
