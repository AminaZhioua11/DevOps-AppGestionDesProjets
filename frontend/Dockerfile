FROM node:24-bookworm-slim AS build
WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci
COPY angular.json tsconfig*.json ./
COPY src ./src
COPY public ./public
RUN npm run build
RUN output="$(find dist -path '*/browser/index.html' -print -quit)" \
    && test -n "$output" \
    && mkdir /site \
    && cp -a "$(dirname "$output")/." /site/

FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /site/ /usr/share/nginx/html/
