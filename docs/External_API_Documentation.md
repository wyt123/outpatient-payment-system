# 医院支付系统外部接口文档

## 概述

本文档描述医院支付系统提供的外部接口，用于第三方系统对接。所有接口均基于RESTful风格，使用JSON格式进行数据交换。

## 基础信息

- **基础URL**: `http://your-server/api/external`
- **请求方法**: POST
- **内容类型**: application/json
- **字符编码**: UTF-8

## 通用响应格式

所有接口统一返回以下格式：

```json
{
  "code": 200,        // 状态码：200成功，其他失败
  "message": "操作成功", // 响应消息
  "data": {},         // 响应数据
  "timestamp": "2023-12-19 10:30:00" // 响应时间
}
```

## 接口列表

### 1. 创建收费详情记录

**接口地址**: `/payment-detail`

**功能说明**: 创建收费详情记录，包含药品清单、数量、单价等信息

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| cashierCode | String | 是 | 收费员编码 |
| patientName | String | 是 | 患者姓名 |
| totalAmount | Double | 是 | 总金额（单位：元） |
| detailInfo | String | 是 | 收费详情JSON字符串 |
| cashierIpAddress | String | 是 | 收费窗口IP地址 |

**detail_info格式示例**:
```json
{
  "Detail": [
    {
      "ItmDesc": "药品A",
      "Qty": "2",
      "Price": "5000",
      "Amount": "10000"
    },
    {
      "ItmDesc": "检查费",
      "Qty": "1",
      "Price": "3000",
      "Amount": "3000"
    }
  ]
}
```

**请求示例**:
```json
{
  "cashierCode": "CASHIER001",
  "patientName": "张三",
  "totalAmount": 13000,
  "detailInfo": "{\"Detail\":[{\"ItmDesc\":\"药品A\",\"Qty\":\"2\",\"Price\":\"5000\",\"Amount\":\"10000\"},{\"ItmDesc\":\"检查费\",\"Qty\":\"1\",\"Price\":\"3000\",\"Amount\":\"3000\"}]}",
  "cashierIpAddress": "192.168.1.100"
}
```

**返回示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "cashierCode": "CASHIER001",
    "patientName": "张三",
    "windowCode": "DEFAULT",
    "type": 1,
    "totalAmount": 13000,
    "detailInfo": "{\"Detail\":[{\"ItmDesc\":\"药品A\",\"Qty\":\"2\",\"Price\":\"5000\",\"Amount\":\"10000\"},{\"ItmDesc\":\"检查费\",\"Qty\":\"1\",\"Price\":\"3000\",\"Amount\":\"3000\"}]}",
    "createTime": "2023-12-19 10:30:00",
    "updateTime": "2023-12-19 10:30:00",
    "createBy": "CASHIER001",
    "updateBy": null,
    "remark": null,
    "cashierIpAddress": "192.168.1.100",
    "displayIpAddress": "192.168.1.200"
  },
  "timestamp": "2023-12-19 10:30:00"
}
```

### 2. 创建支付方式明细

**接口地址**: `/payment-method`

**功能说明**: 创建支付方式明细记录，包含各种支付方式的金额

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| cashierCode | String | 是 | 收费员编码 |
| patientName | String | 是 | 患者姓名 |
| totalAmount | Long | 是 | 总金额（单位：分） |
| detailInfo | String | 是 | 支付方式JSON字符串 |
| cashierIpAddress | String | 是 | 收费窗口IP地址 |

**detail_info格式示例**:
```json
{
  "YbPayment": 50.00,    // 医保支付
  "TcPayment": 30.00,    // 统筹支付
  "WxPayment": 20.00,    // 微信支付
  "ZfbPayment": 10.00,   // 支付宝支付
  "YhkPayment": 15.00,   // 银行卡支付
  "XjPayment": 5.00      // 现金支付
}
```

**请求示例**:
```json
{
  "cashierCode": "CASHIER001",
  "patientName": "张三",
  "totalAmount": 130.00,
  "detailInfo": "{\"YbPayment\":50.00,\"TcPayment\":30.00,\"WxPayment\":20.00,\"ZfbPayment\":10.00,\"YhkPayment\":15.00,\"XjPayment\":5.00}",
  "cashierIpAddress": "192.168.1.100"
}
```

**返回示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 2,
    "cashierCode": "CASHIER001",
    "patientName": "张三",
    "windowCode": "DEFAULT",
    "type": 2,
    "totalAmount": 130.00,
    "detailInfo": "{\"YbPayment\":50.00,\"TcPayment\":30.00,\"WxPayment\":20.00,\"ZfbPayment\":10.00,\"YhkPayment\":15.00,\"XjPayment\":5.00}",
    "createTime": "2023-12-19 10:35:00",
    "updateTime": "2023-12-19 10:35:00",
    "createBy": "CASHIER001",
    "updateBy": null,
    "remark": null,
    "cashierIpAddress": "192.168.1.100",
    "displayIpAddress": "192.168.1.200"
  },
  "timestamp": "2023-12-19 10:35:00"
}
```

### 3. 创建退费方式明细

**接口地址**: `/refund-detail`

**功能说明**: 创建退费方式明细记录，包含各种退费方式的金额

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| cashierCode | String | 是 | 收费员编码 |
| patientName | String | 是 | 患者姓名 |
| totalAmount | Long | 是 | 总金额（单位：分） |
| detailInfo | String | 是 | 退费方式JSON字符串 |
| cashierIpAddress | String | 是 | 收费窗口IP地址 |

**detail_info格式示例**:
```json
{
  "YbPayment": 30.00,    // 医保退款
  "TcPayment": 10.00,    // 统筹退款
  "WxPayment": 5.00,     // 微信退款
  "ZfbPayment": 0,      // 支付宝退款
  "YhkPayment": 0,      // 银行卡退款
  "XjPayment": 5.00      // 现金退款
}
```

**请求示例**:
```json
{
  "cashierCode": "CASHIER001",
  "patientName": "张三",
  "totalAmount": 50.00,
  "detailInfo": "{\"YbPayment\":30.00,\"TcPayment\":10.00,\"WxPayment\":5.00,\"ZfbPayment\":0,\"YhkPayment\":0,\"XjPayment\":5.00}",
  "cashierIpAddress": "192.168.1.100"
}
```

**返回示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 3,
    "cashierCode": "CASHIER001",
    "patientName": "张三",
    "windowCode": "DEFAULT",
    "type": 3,
    "totalAmount": 5000,
    "detailInfo": "{\"YbPayment\":3000,\"TcPayment\":1000,\"WxPayment\":500,\"ZfbPayment\":0,\"YhkPayment\":0,\"XjPayment\":500}",
    "createTime": "2023-12-19 10:40:00",
    "updateTime": "2023-12-19 10:40:00",
    "createBy": "CASHIER001",
    "updateBy": null,
    "remark": null,
    "cashierIpAddress": "192.168.1.100",
    "displayIpAddress": "192.168.1.200"
  },
  "timestamp": "2023-12-19 10:40:00"
}
```

### 4. 创建预约记录

**接口地址**: `/appointment`

**功能说明**: 创建预约记录，包含预约详情信息

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| cashierCode | String | 是 | 收费员编码 |
| patientName | String | 是 | 患者姓名 |
| detailInfo | String | 是 | 预约详情JSON字符串 |
| cashierIpAddress | String | 是 | 收费窗口IP地址 |

**detail_info格式示例**:
```json
{
  "appointmentItem": "CT检查",        // 预约项目
  "appointmentDate": "2023-12-20",   // 预约日期
  "appointmentTimeStart": "14:00",    // 预约开始时间
  "appointmentTimeEnd": "15:00",      // 预约结束时间
  "location": "放射科2号检查室",       // 预约地点
  "notes": "请提前30分钟到达，携带身份证" // 注意事项
}
```

**请求示例**:
```json
{
  "cashierCode": "CASHIER001",
  "patientName": "张三",
  "detailInfo": "{\"appointmentItem\":\"CT检查\",\"appointmentDate\":\"2023-12-20\",\"appointmentTimeStart\":\"14:00\",\"appointmentTimeEnd\":\"15:00\",\"location\":\"放射科2号检查室\",\"notes\":\"请提前30分钟到达，携带身份证\"}",
  "cashierIpAddress": "192.168.1.100"
}
```

**返回示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "cashierCode": "CASHIER001",
    "patientName": "张三",
    "windowCode": "DEFAULT",
    "appointmentTime": "2023-12-19 10:45:00",
    "detailInfo": "{\"appointmentItem\":\"CT检查\",\"appointmentDate\":\"2023-12-20\",\"appointmentTimeStart\":\"14:00\",\"appointmentTimeEnd\":\"15:00\",\"location\":\"放射科2号检查室\",\"notes\":\"请提前30分钟到达，携带身份证\"}",
    "createTime": "2023-12-19 10:45:00",
    "updateTime": "2023-12-19 10:45:00",
    "createBy": "CASHIER001",
    "updateBy": null,
    "remark": null,
    "cashierIpAddress": "192.168.1.100",
    "displayIpAddress": "192.168.1.200"
  },
  "timestamp": "2023-12-19 10:45:00"
}
```

## 系统处理流程

1. 接收请求并验证参数
2. 根据收费窗口IP地址查找对应的显示屏IP地址
3. 保存记录到数据库
4. 异步转发请求参数到显示屏系统

## 错误处理

| 错误码 | 说明 | 处理建议 |
|--------|------|----------|
| 400 | 请求参数错误 | 检查请求参数格式和必填字段 |
| 500 | 服务器内部错误 | 检查请求参数是否超出系统限制，联系系统管理员 |

## 测试方法

### 使用cURL

```bash
# 创建收费详情
curl -X POST http://localhost:8080/api/api/external/payment-detail \
  -H "Content-Type: application/json" \
  -d '{
    "cashierCode": "CASHIER001",
    "patientName": "张三",
    "totalAmount": 13000,
    "detailInfo": "{\"Detail\":[{\"ItmDesc\":\"药品A\",\"Qty\":\"2\",\"Price\":\"5000\",\"Amount\":\"10000\"}]}",
    "cashierIpAddress": "192.168.1.100"
  }'
```

## 注意事项

1. 所有金额字段单位为分
2. detail_info字段必须是有效的JSON字符串
3. 收费窗口IP地址必须在系统中已配置对应的显示屏IP地址
4. 系统会自动将请求参数异步转发到显示屏，无需额外处理