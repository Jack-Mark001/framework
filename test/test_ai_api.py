import requests
import os
import json

# 获取API密钥
api_key = os.environ.get('DEEPSEEK') or os.environ.get('deepseek') or os.environ.get('DASHSCOPE_API_KEY')

if not api_key:
    print("错误: 未找到API密钥环境变量")
    exit(1)

print(f"使用API密钥(前5位): {api_key[:5]}...")

# 测试通义千问API
url = "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions"
headers = {
    "Authorization": f"Bearer {api_key}",
    "Content-Type": "application/json"
}
data = {
    "model": "qwen-turbo",
    "messages": [
        {
            "role": "user",
            "content": "Hello"
        }
    ]
}

try:
    response = requests.post(url, headers=headers, json=data)
    print(f"状态码: {response.status_code}")
    print(f"响应内容: {response.text}")
    
    if response.status_code == 200:
        result = response.json()
        if 'choices' in result and len(result['choices']) > 0:
            print("✓ API密钥有效！")
        else:
            print("✗ API响应格式异常")
    else:
        print("✗ API调用失败")
except Exception as e:
    print(f"请求失败: {e}")