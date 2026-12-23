
# Use lightweight Nginx web server
FROM nginx:alpine

# Remove default Nginx welcome page
RUN rm -rf /usr/share/nginx/html/*

# Copy frontend application files
COPY . /usr/share/nginx/html/

# Nginx listens on port 80
EXPOSE 80
