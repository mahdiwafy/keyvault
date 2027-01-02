FROM node:22-alpine
WORKDIR /app
COPY package.json relay.mjs ./
RUN npm install --omit=dev
ENV RELAY_BIND=0.0.0.0:7400
EXPOSE 7400
USER node
CMD ["node","relay.mjs"]
