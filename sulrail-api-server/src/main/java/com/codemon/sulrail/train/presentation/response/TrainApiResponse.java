package com.codemon.sulrail.train.presentation.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JacksonXmlRootElement(localName = "response")
public class TrainApiResponse {

    @JacksonXmlProperty(localName = "header")
    private Header header;

    @JacksonXmlProperty(localName = "body")
    private Body body;

    public Header getHeader() { return header; }
    public Body getBody() { return body; }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Header {
        @JacksonXmlProperty(localName = "resultCode")
        private String resultCode;
        @JacksonXmlProperty(localName = "resultMsg")
        private String resultMsg;
        public String getResultCode() { return resultCode; }
        public String getResultMsg() { return resultMsg; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Body {
        @JacksonXmlProperty(localName = "items")
        private Items items;
        @JacksonXmlProperty(localName = "numOfRows")
        private int numOfRows;
        @JacksonXmlProperty(localName = "pageNo")
        private int pageNo;
        @JacksonXmlProperty(localName = "totalCount")
        private int totalCount;
        public Items getItems() { return items; }
        public int getNumOfRows() { return numOfRows; }
        public int getPageNo() { return pageNo; }
        public int getTotalCount() { return totalCount; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Items {
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "item")
        private List<Item> item;
        public List<Item> getItem() { return item == null ? new ArrayList<>() : item; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Item {
        @JacksonXmlProperty(localName = "trainno")
        private int trainno;
        @JacksonXmlProperty(localName = "depplacename")
        private String depplacename;
        @JacksonXmlProperty(localName = "arrplacename")
        private String arrplacename;
        @JacksonXmlProperty(localName = "depplandtime")
        private String depplandtime;
        @JacksonXmlProperty(localName = "arrplandtime")
        private String arrplandtime;
        @JacksonXmlProperty(localName = "traingradename")
        private String traingradename;
        @JacksonXmlProperty(localName = "adultcharge")
        private int adultcharge;

        public Item() {}

        // XML 태그명 getter
        public int getTrainno() { return trainno; }
        public String getDepplacename() { return depplacename; }
        public String getArrplacename() { return arrplacename; }
        public String getDepplandtime() { return depplandtime; }
        public String getArrplandtime() { return arrplandtime; }
        public String getTraingradename() { return traingradename; }
        public int getAdultcharge() { return adultcharge; }

        // camelCase getter (서비스단에서 쓸 때 편하게)
        public int getTrainNo() { return trainno; }
        public String getDepPlaceName() { return depplacename; }
        public String getArrPlaceName() { return arrplacename; }
        public String getDepPlanTime() { return depplandtime; }
        public String getArrPlanTime() { return arrplandtime; }
        public String getTrainGradeName() { return traingradename; }
        public int getAdultCharge() { return adultcharge; }
    }
}
