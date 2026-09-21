FROM node:18-alpine AS build
WORKDIR /web
COPY utum-uk-ui/package.json ./
RUN npm install --registry=https://registry.npmmirror.com
COPY utum-uk-ui ./
RUN npm run build:prod

FROM nginx:1.27-alpine
COPY docker/nginx/conf/default.conf /etc/nginx/conf.d/default.conf
COPY --from=build /web/dist /usr/share/nginx/html
EXPOSE 80
