# 安卓端显示接口文档

## 概述

本文档描述医院支付系统向安卓显示屏设备转发的接口数据格式和规范。安卓端需要实现一个HTTP服务器，接收并处理来自支付系统的转发请求。

## 接口信息

- **接口路径**: `/api/display/request`
- **请求方法**: POST
- **内容类型**: application/json
- **字符编码**: UTF-8

## 请求格式

所有转发请求都使用 `ExternalApiRequest` 对象作为请求体，包含以下字段：

```json
{
  "cashierCode": "string",      // 收费员编码
  "patientName": "string",      // 患者姓名
  "totalAmount": number,         // 总金额（单位：分），预约记录可选
  "detailInfo": "string",        // 详情信息（JSON格式字符串）
  "cashierIpAddress": "string",  // 收费窗口IP地址
  "apiType": number              // 接口类型：1-收费详情，2-支付方式，3-退费方式，4-预约记录
}
```

## 接口类型与数据格式

### 1. 收费详情 (apiType=1)

**用途**：显示收费项目的详细信息，包括药品、检查项目等。

**数据格式**：
```json
{
  "cashierCode": "CASHIER001",
  "patientName": "张三",
  "totalAmount": 13000,
  "detailInfo": "{\"Detail\":[{\"ItmDesc\":\"药品A\",\"Qty\":\"2\",\"Price\":\"5000\",\"Amount\":\"10000\"},{\"ItmDesc\":\"药品B\",\"Qty\":\"1\",\"Price\":\"8000\",\"Amount\":\"8000\"},{\"ItmDesc\":\"检查费\",\"Qty\":\"1\",\"Price\":\"3000\",\"Amount\":\"3000\"}]}",
  "cashierIpAddress": "192.168.1.100",
  "apiType": 1
}
```

**DetailInfo解析**：
```json
{
  "Detail": [
    {
      "ItmDesc": "药品A",    // 项目描述
      "Qty": "2",            // 数量
      "Price": "5000",       // 单价（单位：分）
      "Amount": "10000"      // 金额（单位：分）
    },
    {
      "ItmDesc": "药品B",    // 项目描述
      "Qty": "1",            // 数量
      "Price": "8000",       // 单价（单位：分）
      "Amount": "8000"       // 金额（单位：分）
    },
    {
      "ItmDesc": "检查费",    // 项目描述
      "Qty": "1",            // 数量
      "Price": "3000",       // 单价（单位：分）
      "Amount": "3000"       // 金额（单位：分）
    }
  ],
  "errorMessage": "错误信息（可选）" // 错误信息，仅在出错时存在
}
```

### 2. 支付方式明细 (apiType=2)

**用途**：显示患者支付方式的详细信息。

**数据格式**：
```json
{
  "cashierCode": "CASHIER001",
  "patientName": "张三",
  "totalAmount": 130.00,
  "detailInfo": "{\"YbPayment\":50.00,\"TcPayment\":30.00,\"WxPayment\":20.00,\"ZfbPayment\":10.00,\"YhkPayment\":15.00,\"XjPayment\":5.00}",
  "cashierIpAddress": "192.168.1.100",
  "apiType": 2
}
```

**DetailInfo解析**：
```json
{
  "YbPayment": 50.00,      // 医保支付（单位：元）
  "TcPayment": 30.00,      // 统筹支付（单位：元）
  "WxPayment": 20.00,      // 微信支付（单位：元）
  "ZfbPayment": 10.00,     // 支付宝支付（单位：元）
  "YhkPayment": 15.00,     // 银行卡支付（单位：元）
  "XjPayment": 5.00,       // 现金支付（单位：元）
  "errorMessage": "错误信息（可选）" // 错误信息，仅在出错时存在
}
```

### 3. 退费方式明细 (apiType=3)

**用途**：显示患者退费方式的详细信息。

**数据格式**：
```json
{
  "cashierCode": "CASHIER001",
  "patientName": "张三",
  "totalAmount": 50.00,
  "detailInfo": "{\"YbPayment\":30.00,\"TcPayment\":10.00,\"WxPayment\":5.00,\"ZfbPayment\":0,\"YhkPayment\":0,\"XjPayment\":5.00}",
  "cashierIpAddress": "192.168.1.100",
  "apiType": 3
}
```

**DetailInfo解析**：
```json
{
  "YbPayment": 30.00,      // 医保退款（单位：元）
  "TcPayment": 10.00,      // 统筹退款（单位：元）
  "WxPayment": 5.00,       // 微信退款（单位：元）
  "ZfbPayment": 0,        // 支付宝退款（单位：元）
  "YhkPayment": 0,        // 银行卡退款（单位：元）
  "XjPayment": 5.00,       // 现金退款（单位：元）
  "errorMessage": "错误信息（可选）" // 错误信息，仅在出错时存在
}
```

### 4. 预约记录 (apiType=4)

**用途**：显示患者预约信息。

**数据格式**：
```json
{
  "cashierCode": "CASHIER001",
  "patientName": "张三",
  "detailInfo": "{\"appointmentItem\":\"CT检查\",\"appointmentDate\":\"2023-12-20\",\"appointmentTimeStart\":\"14:00\",\"appointmentTimeEnd\":\"15:00\",\"location\":\"放射科2号检查室\",\"notes\":\"请提前30分钟到达，携带身份证\"}",
  "cashierIpAddress": "192.168.1.100",
  "apiType": 4
}
```

**DetailInfo解析**：
```json
{
  "appointmentItem": "CT检查",        // 预约项目
  "appointmentDate": "2023-12-20",   // 预约日期
  "appointmentTimeStart": "14:00",    // 预约开始时间
  "appointmentTimeEnd": "15:00",      // 预约结束时间
  "location": "放射科2号检查室",       // 预约地点
  "notes": "请提前30分钟到达，携带身份证", // 注意事项
  "errorMessage": "错误信息（可选）" // 错误信息，仅在出错时存在
}
```

## 接口类型识别方法

安卓端可以通过以下方式识别接口类型：

### 方法1：通过apiType字段（推荐）
现在所有转发请求都包含apiType字段，直接使用该字段识别接口类型：
- 1: 收费详情
- 2: 支付方式明细
- 3: 退费方式明细
- 4: 预约记录

### 方法2：通过totalAmount字段
- 收费详情、支付方式明细、退费方式明细：有totalAmount字段
- 预约记录：没有totalAmount字段或为null

### 方法3：通过detailInfo的JSON结构
- 收费详情：包含"Detail"数组
- 支付方式明细：包含YbPayment、TcPayment等支付字段
- 退费方式明细：包含YbPayment、TcPayment等退款字段（结构与支付方式相同）
- 预约记录：包含appointmentType、appointmentDate等预约字段

## 安卓端实现建议

### 1. HTTP服务器实现

使用Android的HTTP服务器库（如NanoHTTPD）实现一个简单的HTTP服务器：

```java
public class DisplayHttpServer extends NanoHTTPD {
    public DisplayHttpServer(int port) {
        super(port);
    }
    
    @Override
    public Response serve(IHTTPSession session) {
        String uri = session.getUri();
        
        if ("/api/display/request".equals(uri) && Method.POST.equals(session.getMethod())) {
            try {
                // 读取请求体
                Map<String, String> files = session.getFiles();
                String postData = files.get("postData");
                
                // 解析JSON
                ExternalApiRequest request = parseJson(postData);
                
                // 根据apiType处理不同的显示逻辑
                processDisplayRequest(request);
                
                // 返回成功响应
                return newFixedLengthResponse(Response.Status.OK, "application/json", 
                    "{\"code\":200,\"message\":\"接收成功\"}");
            } catch (Exception e) {
                return newFixedLengthResponse(Response.Status.INTERNAL_ERROR, "application/json", 
                    "{\"code\":500,\"message\":\"处理失败：" + e.getMessage() + "\"}");
            }
        }
        
        return newFixedLengthResponse(Response.Status.NOT_FOUND, "application/json", 
            "{\"code\":404,\"message\":\"接口不存在\"}");
    }
    
    private void processDisplayRequest(ExternalApiRequest request) {
        switch (request.getApiType()) {
            case 1:
                displayPaymentDetail(request);
                break;
            case 2:
                displayPaymentMethod(request);
                break;
            case 3:
                displayRefundMethod(request);
                break;
            case 4:
                displayAppointmentRecord(request);
                break;
            default:
                Log.e("DisplayServer", "未知的接口类型: " + request.getApiType());
        }
    }
    
    private void displayPaymentDetail(ExternalApiRequest request) {
        // 解析detailInfo中的收费详情
        PaymentDetail detail = parsePaymentDetail(request.getDetailInfo());
        
        // 更新UI显示收费详情
        runOnUiThread(() -> {
            // 设置患者姓名
            patientNameTextView.setText(request.getPatientName());
            
            // 设置总金额（单位：元）
            totalAmountTextView.setText(String.format("%.2f", request.getTotalAmount()));
            
            // 显示收费项目列表
            displayPaymentItems(detail.getDetail());
        });
    }
    
    // 其他显示方法...
}
```

### 2. 数据模型类

```java
public class ExternalApiRequest {
    private String cashierCode;
    private String patientName;
    private Double totalAmount;
    private String detailInfo;
    private String cashierIpAddress;
    private Integer apiType;
    
    // getters and setters
}

public class PaymentDetail {
    private List<PaymentItem> Detail;
    private String errorMessage;
    
    // getters and setters
}

public class PaymentItem {
    private String ItmDesc;
    private String Qty;
    private String Price;
    private String Amount;
    
    // getters and setters
}

public class PaymentMethodInfo {
    private Long YbPayment;
    private Long TcPayment;
    private Long WxPayment;
    private Long ZfbPayment;
    private Long YhkPayment;
    private Long XjPayment;
    private String errorMessage;
    
    // getters and setters
}

public class AppointmentInfo {
    private String appointmentItem;      // 预约项目
    private String appointmentDate;       // 预约日期
    private String appointmentTimeStart;  // 预约开始时间
    private String appointmentTimeEnd;    // 预约结束时间
    private String location;             // 预约地点
    private String notes;                // 注意事项
    private String errorMessage;          // 错误信息
    
    // getters and setters
}
```

### 3. UI布局建议

根据不同的接口类型设计不同的UI布局：

1. **收费详情**：使用表格或列表显示收费项目
2. **支付方式明细**：使用饼图或条形图显示各支付方式占比
3. **退费方式明细**：使用饼图或条形图显示各退费方式占比
4. **预约记录**：使用卡片式布局显示预约信息

### 4. 错误处理

1. **网络错误**：显示网络连接失败提示
2. **数据解析错误**：显示数据格式错误提示
3. **业务错误**：显示detailInfo中的errorMessage

## 测试方法

使用curl命令模拟发送请求：

```bash
# 收费详情
curl -X POST http://[设备IP]:8080/api/display/request \
  -H "Content-Type: application/json" \
  -d '{
    "cashierCode": "CASHIER001",
    "patientName": "张三",
    "totalAmount": 13000,
    "detailInfo": "{\"Detail\":[{\"ItmDesc\":\"药品A\",\"Qty\":\"2\",\"Price\":\"5000\",\"Amount\":\"10000\"}]}",
    "cashierIpAddress": "192.168.1.100",
    "apiType": 1
  }'
```

## 注意事项

1. **金额单位**：所有金额字段单位均为"分"，显示时需要转换为"元"
2. **错误处理**：检查detailInfo中是否包含errorMessage字段
3. **性能考虑**：处理请求时避免阻塞UI线程
4. **安全性**：考虑添加简单的认证机制，防止未授权访问
5. **日志记录**：记录接收到的请求和处理结果，便于调试