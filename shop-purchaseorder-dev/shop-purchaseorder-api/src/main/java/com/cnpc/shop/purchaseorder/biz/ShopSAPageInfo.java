package com.cnpc.shop.purchaseorder.biz;

import lombok.Getter;
import lombok.Setter;
import org.dromara.easyes.core.biz.PageSerializable;

import java.util.List;

/**
 * @author LXT
 */
@Getter
@Setter
public class ShopSAPageInfo<T> extends PageSerializable<T> {
    private List<Object> searchAfter;
    private int pageSize;
    private int pages;
    private List<String> sortParamType;
    private List<String> sortParam;
    private List<Object> nextSearchAfter;
    private List<Object> preSearchAfter;
    private Integer orderTotalSize;

    @Override
    public String toString() {
        return "ShopSAPageInfo{searchAfter=" + this.searchAfter + ", pageSize=" + this.pageSize + ", pages=" + this.pages + ", nextSearchAfter=" + this.nextSearchAfter + ", total=" + this.total + ", list=" + this.list + '}';
    }

    public ShopSAPageInfo() {
    }
//
//    public List<Object> getSearchAfter() {
//        return this.searchAfter;
//    }
//
//    public int getPageSize() {
//        return this.pageSize;
//    }
//
//    public int getPages() {
//        return this.pages;
//    }
//
//    public List<Object> getNextSearchAfter() {
//        return this.nextSearchAfter;
//    }
//
//    public void setSearchAfter(List<Object> searchAfter) {
//        this.searchAfter = searchAfter;
//    }
//
//    public void setPageSize(int pageSize) {
//        this.pageSize = pageSize;
//    }
//
//    public void setPages(int pages) {
//        this.pages = pages;
//    }
//
//    public void setNextSearchAfter(List<Object> nextSearchAfter) {
//        this.nextSearchAfter = nextSearchAfter;
//    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        } else if (!(o instanceof ShopSAPageInfo)) {
            return false;
        } else {
            ShopSAPageInfo<?> other = (ShopSAPageInfo)o;
            if (!other.canEqual(this)) {
                return false;
            } else if (this.getPageSize() != other.getPageSize()) {
                return false;
            } else if (this.getPages() != other.getPages()) {
                return false;
            } else {
                Object this$searchAfter = this.getSearchAfter();
                Object other$searchAfter = other.getSearchAfter();
                if (this$searchAfter == null) {
                    if (other$searchAfter != null) {
                        return false;
                    }
                } else if (!this$searchAfter.equals(other$searchAfter)) {
                    return false;
                }

                Object this$nextSearchAfter = this.getNextSearchAfter();
                Object other$nextSearchAfter = other.getNextSearchAfter();
                if (this$nextSearchAfter == null) {
                    if (other$nextSearchAfter != null) {
                        return false;
                    }
                } else if (!this$nextSearchAfter.equals(other$nextSearchAfter)) {
                    return false;
                }

                return true;
            }
        }
    }

    @Override
    protected boolean canEqual(Object other) {
        return other instanceof ShopSAPageInfo;
    }

    @Override
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        result = result * 59 + this.getPageSize();
        result = result * 59 + this.getPages();
        Object $searchAfter = this.getSearchAfter();
        result = result * 59 + ($searchAfter == null ? 43 : $searchAfter.hashCode());
        Object $nextSearchAfter = this.getNextSearchAfter();
        result = result * 59 + ($nextSearchAfter == null ? 43 : $nextSearchAfter.hashCode());
        return result;
    }
}
