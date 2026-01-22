import axios from "axios";

// 定义查询参数
const queryParams = {
  departure_station: "北京南",
  arrival_station: "上海虹桥",
  departure_date: "2024-01-15",
  train_type: "高铁"
};

// 使用 POST 请求，传递 JSON 数据
axios.post('http://localhost:8080/api/tickets/query', queryParams)
.then(response => {
  console.log(response.data);
})
.catch(error => {
  console.error('Error:', error);
});