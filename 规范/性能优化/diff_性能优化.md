# diff_性能优化 — useful-all

本仓性能差异落点：网页与后端服务，动画合成属性对应 CSS transform/opacity，禁止动画改宽高触发回流；占位隐藏用 visibility 占位不用 display:none 撑塌；缓存有上限回收不串账号。
