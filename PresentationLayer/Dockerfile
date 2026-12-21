# Local demo server; production hosting is a separate decision.
FROM node:25-alpine
WORKDIR /home/node/app
COPY --chown=node:node package.json package-lock.json ./
RUN chown node:node /home/node/app
USER node
RUN npm ci
COPY --chown=node:node index.html vite.config.js ./
COPY --chown=node:node public public
COPY --chown=node:node src src
EXPOSE 5173
CMD ["npm", "run", "dev", "--", "--host", "0.0.0.0"]
