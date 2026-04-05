// 根据环境动态配置API基础地址
const getApiBaseUrl = () => {
  // 1. 检测是否通过网络IP访问（手机访问的情况）
  if (typeof window !== 'undefined') {
    const hostname = window.location.hostname;
    // 如果不是localhost访问，说明是通过网络IP访问的
    if (hostname !== 'localhost' && hostname !== '127.0.0.1') {
      // 使用当前访问的hostname，但保持8081端口
      return `http://${hostname}:8081`;
    }
  }
  // 2. 默认使用localhost（本地开发）
  return 'http://localhost:8081';
};
// export const imageBaseUrl = '/api'; //Web后端的服务器地址
// export const baseUrl = '/api';
export const imageBaseUrl = getApiBaseUrl(); //Web后端的服务器地址
export const baseUrl = imageBaseUrl;  // 不要加斜杠，避免双斜杠问题
export const imgUploadUrl = imageBaseUrl + '/images/upload';
export const imageOssBaseUrl = 'https://lzhsama.oss-cn-hangzhou.aliyuncs.com/'; //阿里云OSS图片访问地址
export const defaultImageSrc = '/images/logo.png';
