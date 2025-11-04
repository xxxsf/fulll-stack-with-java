/** @type {import('next').NextConfig} */
const nextConfig = {
  // 代理到 http://localhost:8080/api/:path*
  async rewrites() {
    return [
      {
        source: '/api/:path*',
        destination: 'http://localhost:8080/api/:path*',
      },
    ]
  },
}

module.exports = nextConfig