# 医院支付系统转发接口数据格式文档

## 概述

本文档详细描述医院支付系统向安卓显示屏端转发的4个接口的数据格式。所有接口都使用相同的URL路径和HTTP方法，但通过请求体中的数据结构区分不同类型的接口。

## 转发基础信息

- **请求URL**: `http://[显示屏IP]/api/display/request`
- **请求方法**: POST
- **Content-Type**: application/json
- **字符编码**: UTF-8
- **超时设置**: 2秒

## 转发数据结构

所有转发请求都使用 `ExternalApiRequest` 对象作为请求体，包含以下通用字段：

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

## 1. 收费详情转发 (类型: 1)

### 转发触发条件
当外部系统调用 `/api/external/payment-detail` 接口时触发转发。

### 完整转发数据格式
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

### detailInfo 字段解析
detailInfo 是一个JSON字符串，包含以下结构：

```json
{
  "Detail": [
    {
      "ItmDesc": "药品A",     // 项目描述
      "Qty": "2",            // 数量（字符串格式）
      "Price": "5000",       // 单价（单位：分，字符串格式）
      "Amount": "10000"      // 金额（单位：分，字符串格式）
    },
    {
      "ItmDesc": "药品B",     // 项目描述
      "Qty": "1",            // 数量（字符串格式）
      "Price": "8000",       // 单价（单位：分，字符串格式）
      "Amount": "8000"       // 金额（单位：分，字符串格式）
    },
    {
      "ItmDesc": "检查费",    // 项目描述
      "Qty": "1",            // 数量（字符串格式）
      "Price": "3000",       // 单价（单位：分，字符串格式）
      "Amount": "3000"       // 金额（单位：分，字符串格式）
    }
  ],
  "errorMessage": "未找到对应的显示屏IP地址，窗口IP：192.168.1.100" // 错误信息（仅在出错时存在）
}
```

### 特殊情况
如果找不到对应的显示屏IP，会在detailInfo中添加errorMessage字段：
```json
{
  "Detail": [...],
  "errorMessage": "未找到对应的显示屏IP地址，窗口IP：192.168.1.100"
}
```

## 2. 支付方式明细转发 (类型: 2)

### 转发触发条件
当外部系统调用 `/api/external/payment-method` 接口时触发转发。

### 完整转发数据格式
```json
{
  "cashierCode": "CASHIER001",
  "patientName": "张三",
  "totalAmount": 13000,
  "detailInfo": "{\"YbPayment\":5000,\"TcPayment\":3000,\"WxPayment\":2000,\"ZfbPayment\":1000,\"YhkPayment\":1500,\"XjPayment\":500}",
  "cashierIpAddress": "192.168.1.100",
  "apiType": 2
}
```

### detailInfo 字段解析
detailInfo 是一个JSON字符串，包含以下结构：

```json
{
  "YbPayment": 50.00,      // 医保支付（单位：元）
  "TcPayment": 30.00,      // 统筹支付（单位：元）
  "WxPayment": 20.00,      // 微信支付（单位：元）
  "ZfbPayment": 10.00,     // 支付宝支付（单位：元）
  "YhkPayment": 15.00,     // 银行卡支付（单位：元）
  "XjPayment": 5.00,       // 现金支付（单位：元）
  "errorMessage": "未找到对应的显示屏IP地址，窗口IP：192.168.1.100" // 错误信息（仅在出错时存在）
}
```

### 特殊情况
如果找不到对应的显示屏IP，会在detailInfo中添加errorMessage字段：
```json
{
  "YbPayment": 50.00,
  "TcPayment": 30.00,
  "WxPayment": 20.00,
  "ZfbPayment": 10.00,
  "YhkPayment": 15.00,
  "XjPayment": 5.00,
  "errorMessage": "未找到对应的显示屏IP地址，窗口IP：192.168.1.100"
}
```

## 3. 退费方式明细转发 (类型: 3)

### 转发触发条件
当外部系统调用 `/api/external/refund-detail` 接口时触发转发。

### 完整转发数据格式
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

### detailInfo 字段解析
detailInfo 是一个JSON字符串，包含以下结构：

```json
{
  "YbPayment": 30.00,      // 医保退款（单位：元）
  "TcPayment": 10.00,      // 统筹退款（单位：元）
  "WxPayment": 5.00,       // 微信退款（单位：元）
  "ZfbPayment": 0,        // 支付宝退款（单位：元）
  "YhkPayment": 0,         // 银行卡退款（单位：元）
  "XjPayment": 5.00,       // 现金退款（单位：元）
  "errorMessage": "未找到对应的显示屏IP地址，窗口IP：192.168.1.100" // 错误信息（仅在出错时存在）
}
```

### 特殊情况
如果找不到对应的显示屏IP，会在detailInfo中添加errorMessage字段：
```json
{
  "YbPayment": 30.00,
  "TcPayment": 10.00,
  "WxPayment": 5.00,
  "ZfbPayment": 0,
  "YhkPayment": 0,
  "XjPayment": 5.00,
  "errorMessage": "未找到对应的显示屏IP地址，窗口IP：192.168.1.100"
}
```

## 4. 预约记录转发 (类型: 4)

### 转发触发条件
当外部系统调用 `/api/external/appointment` 接口时触发转发。

### 完整转发数据格式
```json
{
  "cashierCode": "CASHIER001",
  "patientName": "张三",
  "detailInfo": "{\"appointmentType\":\"CT检查\",\"appointmentDate\":\"2023-12-20\",\"appointmentTime\":\"14:30\",\"department\":\"放射科\",\"doctor\":\"李医生\",\"notes\":\"请提前30分钟到达\"}",
  "cashierIpAddress": "192.168.1.100",
  "apiType": 4
}
```

### detailInfo 字段解析
detailInfo 是一个JSON字符串，包含以下结构：

```json
{
  "appointmentType": "CT检查",       // 预约类型
  "appointmentDate": "2023-12-20",  // 预约日期
  "appointmentTime": "14:30",       // 预约时间
  "department": "放射科",            // 预约科室
  "doctor": "李医生",               // 预约医生
  "notes": "请提前30分钟到达",       // 备注
  "errorMessage": "未找到对应的显示屏IP地址，窗口IP：192.168.1.100" // 错误信息（仅在出错时存在）
}
```

### 特殊情况
如果找不到对应的显示屏IP，会在detailInfo中添加errorMessage字段：
```json
{
  "appointmentType": "CT检查",
  "appointmentDate": "2023-12-20",
  "appointmentTime": "14:30",
  "department": "放射科",
  "doctor": "李医生",
  "notes": "请提前30分钟到达",
  "errorMessage": "未找到对应的显示屏IP地址，窗口IP：192.168.1.100"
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

## 转发流程

1. **接收外部请求**：系统接收外部API请求
2. **数据验证**：验证请求参数格式
3. **保存数据库**：将数据保存到本地数据库
4. **加入队列**：将请求加入内存队列
5. **异步处理**：定时任务从队列中取出消息
6. **查找显示屏IP**：根据收费窗口IP查找对应的显示屏IP
7. **构建转发请求**：使用原始请求对象构建转发请求
8. **发送HTTP请求**：向显示屏发送POST请求
9. **记录日志**：记录转发成功或失败的日志

## 错误处理

### 常见错误情况
1. **找不到显示屏IP**：在detailInfo中添加errorMessage字段
2. **消息过期**：消息在队列中超过30秒会被丢弃
3. **网络异常**：转发失败会记录错误日志
4. **队列满**：队列满时新消息会被丢弃

### 错误信息格式
```json
{
  "errorMessage": "未找到对应的显示屏IP地址，窗口IP：192.168.1.100"
}
```

## 测试示例

### 使用cURL模拟转发请求
```bash
# 收费详情转发
curl -X POST http://[显示屏IP]/api/display/request \
  -H "Content-Type: application/json" \
  -d '{
    "cashierCode": "CASHIER001",
    "patientName": "张三",
    "totalAmount": 130.00,
    "detailInfo": "{\"Detail\":[{\"ItmDesc\":\"药品A\",\"Qty\":\"2\",\"Price\":\"50.00\",\"Amount\":\"100.00\"}]}",
    "cashierIpAddress": "192.168.1.100",
    "apiType": 1
  }'

# 支付方式明细转发
curl -X POST http://[显示屏IP]/api/display/request \
  -H "Content-Type: application/json" \
  -d '{
    "cashierCode": "CASHIER001",
    "patientName": "张三",
    "totalAmount": 130.00,
    "detailInfo": "{\"YbPayment\":50.00,\"TcPayment\":30.00,\"WxPayment\":20.00,\"ZfbPayment\":10.00,\"YhkPayment\":15.00,\"XjPayment\":5.00}",
    "cashierIpAddress": "192.168.1.100",
    "apiType": 2
  }'

# 退费方式明细转发
curl -X POST http://[显示屏IP]/api/display/request \
  -H "Content-Type: application/json" \
  -d '{
    "cashierCode": "CASHIER001",
    "patientName": "张三",
    "totalAmount": 50.00,
    "detailInfo": "{\"YbPayment\":30.00,\"TcPayment\":10.00,\"WxPayment\":5.00,\"ZfbPayment\":0,\"YhkPayment\":0,\"XjPayment\":5.00}",
    "cashierIpAddress": "192.168.1.100",
    "apiType": 3
  }'

# 预约记录转发
curl -X POST http://[显示屏IP]/api/display/request \
  -H "Content-Type: application/json" \
  -d '{
    "cashierCode": "CASHIER001",
    "patientName": "张三",
    "detailInfo": "{\"appointmentType\":\"CT检查\",\"appointmentDate\":\"2023-12-20\",\"appointmentTime\":\"14:30\",\"department\":\"放射科\",\"doctor\":\"李医生\",\"notes\":\"请提前30分钟到达\"}",
    "cashierIpAddress": "192.168.1.100",
    "apiType": 4
  }'
```

## 注意事项

1. **金额单位**：所有金额字段单位为分，显示时需要转换为元
2. **JSON字符串**：detailInfo是JSON格式的字符串，需要先解析
3. **错误处理**：优先检查detailInfo中是否存在errorMessage
4. **网络超时**：转发请求设置了2秒超时，安卓端应快速响应
5. **数据类型**：注意某些字段是字符串格式（如收费详情中的Qty、Price、Amount）
6. **消息顺序**：由于是异步转发，消息到达顺序可能与发送顺序不完全一致