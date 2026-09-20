import store from '@/store'

import {camelToUnderline,underlineToCamelList} from '../../utils/common'


// 监听数据是否打开
function isOpenDB(name, path = "") {
	let dbName = name;
	let dbPath = path || `_doc/${name}.db`;
	//数据库打开了就返回true,否则返回false
	let isopen = plus.sqlite.isOpenDatabase({
		name: dbName,
		path: dbPath
	})
	return isopen
}
// 创建数据库/打开数据库
function openDB(name, path = "") {
	return new Promise((resolve, reject) => {
		plus.sqlite.openDatabase({
			name: name || store.state.project.projectId,
			path: path || `_doc/${name}.db`,
			success: async function(res) {
				// let a = await closeDB(name)
				resolve('success!')
			},
			fail: async (e) =>{
				// let a = await closeDB(name)
				console.log(e)
				reject(e);
			}
		});
	})
}

// 查询所有数据库表名
function queryDBTable(name = store.state.project.projectId, path = "") {
	return new Promise((resolve, reject) => {
		let isOpen = isOpenDB(name)
		if (isOpen) {
			plus.sqlite.selectSql({
				name: name ,
				sql: "select * FROM sqlite_master where type='table'",
				success:async (e)=> {
					// let a = await closeDB(name)
					resolve(e);
				},
				fail: async (e) =>{
					// let a = await closeDB(name)
					console.log(e)
					reject(e);
				}
			})
		} else {
			plus.sqlite.openDatabase({
				name: name ,
				path: path || `_doc/${name}.db`,
				success:async (res)=> {
					plus.sqlite.selectSql({
						name: name,
						sql: "select * FROM sqlite_master where type='table'",
						success:async (res)=> {
							// let a = await closeDB(name)
							resolve(res);
						},
						fail: async (e) =>{
							// let a = await closeDB(name)
							console.log(e)
							reject(e);
						}
					})
					
				},
				fail: async (e) =>{
					// let a = await closeDB(name)
					console.log(e)
					reject(e);
				}
			});
		}


	})
}

/**
 * 创建表
 * data={dbname,tablename,describe}
 */
function createTable(data) {

	// 注意：tabName不能用数字作为表格名的开头
	return new Promise((resolve, reject) => {
		if (data.dbname && data.tablename && data.describe) {
			let {
				dbname,
				tablename,
				describe
			} = data
			let isOpen = isOpenDB(dbname)
			if (isOpen) {
				plus.sqlite.executeSql({
					name: dbname,
					// sql: 'create table if not exists dataList("list" INTEGER PRIMARY KEY AUTOINCREMENT,"id" TEXT,"name" TEXT,"gender" TEXT,"avatar" TEXT)',
					sql: `create table if not exists ${tablename}(${describe})`,
					success:async (e)=> {
						// let a = await closeDB(name)
						resolve(`创建表${tablename}完成`);
					},
					fail:async (e) =>{
						// let a = await closeDB(name)
						reject(e);
					}
				})
			} else {
				plus.sqlite.openDatabase({
					name: dbname,
					path: data.path || `_doc/${dbname}.db`,
					success: function(res) {
						plus.sqlite.executeSql({
							name: dbname,
							// sql: 'create table if not exists dataList("list" INTEGER PRIMARY KEY AUTOINCREMENT,"id" TEXT,"name" TEXT,"gender" TEXT,"avatar" TEXT)',
							sql: `create table if not exists ${tablename}(${JSON.parse(describe) })`,
							success:async (e)=> {
								// let a = await closeDB(name)
								resolve(`创建表${tablename}完成`);
							},
							fail:async (e)=>{
								// let a = await closeDB(name)
								reject(e);
							}
						})
					},
					fail:async (e)=> {
						// let a = await closeDB(name)
						reject('打开数据库失败： ' + JSON.stringify(e))
					}
				});
			}

		} else {
			reject("参数不满足条件")
		}

	})
}

// 查询表是否存在
function isTable(name = store.state.project.projectId, tabName, path = "") {

	return new Promise((resolve, reject) => {
		let isOpen = isOpenDB(name)
		if (isOpen) {
			plus.sqlite.selectSql({
				name: name ,
				sql: `select count(*) as isTable FROM sqlite_master where type='table' and name='${tabName}'`,
				success: async (e)=> {
					
					// let a = await closeDB(name)
					resolve(e[0].isTable ? true : false);

				},
				fail: async (e) =>{
					// let a = await closeDB(name)
					reject(e);

				}
			})
		} else {
			plus.sqlite.openDatabase({
				name: name,
				path: path || `_doc/${name}.db`,
				success:  function(res) {
					plus.sqlite.selectSql({
						name: name,
						sql: `select count(*) as isTable FROM sqlite_master where type='table' and name='${tabName}'`,
						success: async (e) => {
							// let a = await closeDB(name)
							resolve(e[0].isTable ? true : false);
						},
						fail: async (e)=> {
							// let a = await closeDB(name)
							reject(e);

						}
					})
				},
				fail: async function(e) {
					// let a = await closeDB(name)
					reject('failed: ' + JSON.stringify(e))

				}
			});
		}

	})
}

/**
 * 添加数据
 * @param {String} tabName 表名
 * @param {Object} obj 插入数据对象
  * @param {String} name 数据库名
 */
function addSaveData(tabName, obj , name = store.state.project.projectId, path = "") {
	return new Promise((resolve, reject) => {
		if (!obj) {
			return reject("错误");
		}
		let sqlStr;
		if (Array.isArray(obj) && obj.length > 0) {
			let objk = filterNonEmptyKeys(obj[0])
			console.log('过滤为空的键',objk)
			let keys = Object.keys(objk);
			let keyStr = keys.map(camelToUnderline).toString();
			let values = obj.map(row => {
				return '(' + keys.map(key => `'${row[key]}'`).join(',') + ')';
			}).join(',');

			sqlStr = `INSERT INTO ${tabName}(${keyStr}) VALUES ${values}`;
		} else {
			let objk = filterNonEmptyKeys(obj)
			console.log('过滤为空的键',objk)
			let keys = Object.keys(objk);
			let keyStr = keys.map(camelToUnderline).toString();
			let valStr = keys.map(key => `'${obj[key]}'`).join(',');
			sqlStr = `INSERT INTO ${tabName}(${keyStr}) VALUES(${valStr})`;
			console.log('单条插入语句', sqlStr)
		}
			let isOpen = isOpenDB(name)
			if (isOpen) {
				plus.sqlite.executeSql({
					name: name ,
					sql: sqlStr,
					success:async(e)=> {
						console.log('执行成功:',e)
						// let a = await closeDB(name)
						resolve({success:true,msg:"执行成功",code:200});
					},
					fail: async (e)=> {
                        console.log('执行失败:',e)
						// let a = await closeDB(name)
						reject(e);
					}
				})
			} else {
				console.log(path)
				plus.sqlite.openDatabase({
					name: name ,
					path: path || `_doc/${name}.db`,
					success: function(res) {
						console.log('数据库打开成功',res)
						plus.sqlite.executeSql({
							name: name ,
							sql: sqlStr,
							success:async (e)=> {
								console.log('执行成功:',e)
								// let a = await closeDB(name)
								resolve({success:true,msg:"执行成功",code:200});
							},
							fail:async (e) =>{
								console.log('执行失败:',e)
								// let a = await closeDB(name)
								reject(e);
							}
						})

					},
					fail: async function(e) {
						console.log('数据库打开失败',e)
						// let a = await closeDB(name)
						reject('failed: ' + JSON.stringify(e))
					}
				});
			}

	})
}


/**
 * 过滤空值
 * @param obj
 */
function filterNonEmptyKeys(obj) {
	return Object.keys(obj)
		.filter(key => obj[key] !== null && obj[key] !== undefined)
		.reduce((newObj, key) => {
			newObj[key] = obj[key];
			return newObj;
		}, {});
}
/**
 * 简单查询，selectSql为复杂查询
 * @param {String} tabName
 * @param {Object} setData 
 * @param {String} byName 排序值
 * @param {String} byType 正 序倒序
 * @param {String} name 数据库名称
 * @param {String} path 数据库文件地址
 */
function selectDataList(tabName, setData, byName, byType,name = store.state.project.projectId, path = "") {
	let setStr = ''
	let sql = ''
	if (JSON.stringify(setData) !== '{}') {
		let dataKeys = Object.keys(setData)
		dataKeys.forEach((item, index) => {
			console.log(setData[item])
			setStr += (
				`${camelToUnderline(item)}=${JSON.stringify(setData[item])}${dataKeys.length - 1 !== index ? " and " : ""}`)
		})
		sql = `select * from ${tabName} where ${setStr}`
	} else {
		sql = `select * from ${tabName}`
	}
	if (byName && byType) {
		// desc asc
		sql += ` order by ${camelToUnderline(byName)} ${byType}`
	}
	console.log(sql)

	return new Promise((resolve, reject) => {
		if (tabName !== undefined) {
			let isOpen = isOpenDB(name)
			if (isOpen) {
				plus.sqlite.selectSql({
					name: name ,
					sql: sql,
					success: async (e) => {
						// let a = await closeDB(name)
						resolve({rows:underlineToCamelList(e)});
					},
					fail: async (e)=> {
						// let a = await closeDB(name)
						reject(e);
					}
				})
			} else {
				plus.sqlite.openDatabase({
					name: name ,
					path: path || `_doc/${name}.db`,
					success: function(res) {
						plus.sqlite.selectSql({
							name: name ,
							sql: sql,
							success: async (e) => {
								// let a = await closeDB(name)
								resolve({rows:underlineToCamelList(e),code:200});
							},
							fail: async (e)=> {
								// let a = await closeDB(name)
								console.log(e)
								reject(e);
							
							}
						})

					},
					fail: async (e)=> {
						// let a = await closeDB(name)
						console.log(e)
						reject(e);
					}
				});

			}

		} else {
			reject("错误")
		}
	});

}

// 获取数据库分页数据
/**
 *
 * @param {*} tabName  表
 * @param {*} condition 条件对象 
 * @param {*} num 页码
 * @param {*} size 页面大小返回条数
 * @param {*} byName 排序主键字段
 * @param {*} byType 排序类型 desc倒序 / asc正序
 * @param {*} name 数据库
 * @param {*} path 数据库地址
 */
async function queryDataList(tabName,condition, num, size, byName, byType, name = store.state.project.projectId, path = "") {
	let sql = ''
	// 条件sql
	let setStr = ''
	// 总页数
	let count = 0
	let total = 0
	// 分页查询起始索引位置
	let numindex = 0
	console.log('查询条件:',condition)
	await queryCount(tabName,condition,name).then((resNum) => {
		// 计算共是多少页
		total = resNum[0].num
		count = Math.ceil(resNum[0].num / size)
	})
	if (((num - 1) * size) == 0) {
		numindex = 0
	} else {
		numindex = ((num - 1) * size) + 1
	}
	
	if (JSON.stringify(condition) !== '{}') {
		let dataKeys = Object.keys(condition)
		dataKeys.forEach((item, index) => {
			console.log(condition[item])
			setStr += (
				`${camelToUnderline(item)}=${JSON.stringify(condition[item])}${dataKeys.length - 1 !== index ? " and " : ""}`)
		})
		sql = `select * from ${tabName} where ${setStr}`
	} else {
		sql = `select * from ${tabName}`
	}
	
	if (byName && byType) {
		// desc asc
		sql += ` order by ${camelToUnderline(byName)} ${byType}`
	}
	sql += ` limit ${numindex},${size}`
	console.log('sql语句',sql)
	return new Promise((resolve, reject) => {
		if (count < num - 1) {
			reject("无数据")
		} else {
			let isOpen = isOpenDB(name)
			if (isOpen) {
				plus.sqlite.selectSql({
					name: name,
					sql: sql,
					success: async (e)=> {
						// let a = await closeDB(name)
						resolve({rows:underlineToCamelList(e),code:200,total:total});
					},
					fail: async (e)=> {
						// let a = await closeDB(name)
						reject(e);
					}
				})
			} else {
				plus.sqlite.openDatabase({
					name: name,
					path: path || `_doc/${name}.db`,
					success: function(res) {
						plus.sqlite.selectSql({
							name: name,
							// sql: "select * from userInfo limit 3 offset 3",
							sql: sql,
							success: async (e)=> {
								// let a = await closeDB(name)
								resolve({rows:underlineToCamelList(e),code:200,total:total});
							},
							fail: async (e)=> {
								console.log('eee0',e)
								// let a = await closeDB(name)
								reject(e);
							}
						})
					},
					fail: async (e)=> {
						console.log('eee',e)
						// let a = await closeDB(name)
						reject(e);
					}
				});
			}
		}
	});

}

// 查询表数据总条数
function queryCount(tabName,condition,name = store.state.project.projectId, path = "") {
	let sql = ''
	let setStr = ''
	if (JSON.stringify(condition) !== '{}') {
		let dataKeys = Object.keys(condition)
		dataKeys.forEach((item, index) => {
			console.log(condition[item])
			setStr += (
				`${camelToUnderline(item)}=${JSON.stringify(condition[item])}${dataKeys.length - 1 !== index ? " and " : ""}`)
		})
		sql = `select count(*) from ${tabName} where ${setStr}`
	} else {
		sql = `select count(*) from ${tabName}`
	}
	
	return new Promise((resolve, reject) => {
		let isOpen = isOpenDB(name)
		if (isOpen) {
			plus.sqlite.selectSql({
				name: name,
				sql: sql,
				success: async (e)=> {
					// let a = await closeDB(name)
					resolve(e);
				},
				fail: async (e)=> {
					// let a = await closeDB(name)
					reject(e);
				}
			})
		} else {
			plus.sqlite.openDatabase({
				name: name,
				path: path || `_doc/${name}.db`,
				success: function(res) {
					plus.sqlite.selectSql({
						name: name,
						sql: "select count(*) as num from " + tabName,
						success: async (e)=> {
							// let a = await closeDB(name)
							resolve(e);
						},
						fail: async (e)=> {
							// let a = await closeDB(name)
							reject(e);
						}
					})

				},
				fail: async (e)=> {
					// let a = await closeDB(name)
					reject(e);
				}
			});
		}

	})
}


// 自定义查询表数据总条数
function queryDiyCount(diySQL,name = store.state.project.projectId, path = "") {
	return new Promise((resolve, reject) => {
		let isOpen = isOpenDB(name)
		if (isOpen) {
			plus.sqlite.selectSql({
				name: name,
				sql: diySQL,
				success: async (e)=> {
					// let a = await closeDB(name)
					resolve(e.length);
				},
				fail: async (e)=> {
					// let a = await closeDB(name)
					reject(e);
				}
			})
		} else {
			plus.sqlite.openDatabase({
				name: name,
				path: path || `_doc/${name}.db`,
				success: function(res) {
					plus.sqlite.selectSql({
						name: name,
						sql: diySQL,
						success: async (e)=> {
							// let a = await closeDB(name)
							resolve(e.length);
						},
						fail: async (e)=> {
							// let a = await closeDB(name)
							reject(e);
						}
					})

				},
				fail: async (e)=> {
					// let a = await closeDB(name)
					reject(e);
				}
			});
		}

	})
}


// 修改（更新）数据
// 示例：UPDATE COMPANY SET ADDRESS = 'Texas' WHERE ID = 6;
// UPDATE 表名 SET 要修改字段 = '修改内容' WHERE 筛选条件 = 6;
/**
 * 数据更新
 * @param {*} name 数据库名
 * @param {*} tabName 表名
 * @param {*} setData 设置值 （修改字段 + 修改内容）
 * @param {*} setName 筛选条件
 * @param {*} setVal 筛选值
 * @returns 
 */
function updateSqlData( tabName, setData, setName, setVal,name = store.state.project.projectId, path = "") {
	return new Promise((resolve, reject) => {
		let dataSet  = filterNonEmptyKeys(setData)
		if (JSON.stringify(dataSet) !== '{}') {
			let dataKeys = Object.keys(dataSet)
			let setStr = ''
			dataKeys.forEach((item, index) => {
				// console.log(item, setData[item])
				setStr += (
					`${camelToUnderline(item)} = '${dataSet[item]}'${dataKeys.length - 1 !== index ? "," : ""}`
				)
			})
			console.log(setStr)
			let isOpen = isOpenDB(name)
			if (isOpen) {
				plus.sqlite.executeSql({
					name: name,
					sql: `update ${tabName} set ${setStr} where ${camelToUnderline(setName)} = "${setVal}"`,
					success: async (e)=> {
						// let a = await closeDB(name)
						resolve({success:true,msg:"执行成功",code:200});
					},
					fail: async (e)=> {
						// let a = await closeDB(name)
						reject(e);
					}
				})
			} else {
				plus.sqlite.openDatabase({
					name: name,
					path: path || `_doc/${name}.db`,
					success: function(res) {
						plus.sqlite.executeSql({
							name: name,
							sql: `update ${tabName} set ${setStr} where ${camelToUnderline(setName)} = "${setVal}"`,
							success: async (e)=> {
								// let a = await closeDB(name)
								resolve({success:true,msg:"执行成功",code:200});
							},
							fail: async (e)=> {
								// let a = await closeDB(name)
								reject(e);
							}
						})

					},
					fail: async (e)=> {
						// let a = await closeDB(name)
						reject(e);
					}
				});
			}

		} else {
			reject("错误")
		}
	});

}

/**
 * 删除数据
 * @param {*} tabName 表名
 * @param {*} setData 筛选条件
 * @param {*} name 数据库名
 * @param {*} path 数据库缺省地址
 * @returns
 */
function deleteSqlData( tabName,setData = {},name = store.state.project.projectId, path = "") {
	let setStr = ''
	let sql = ''
	return new Promise((resolve, reject) => {
		if (JSON.stringify(setData) !== '{}') {
			let dataKeys = Object.keys(setData)
			dataKeys.forEach((item, index) => {
				console.log(setData[item])
				setStr += (
					`${camelToUnderline(item)}=${JSON.stringify(setData[item])}${dataKeys.length - 1 !== index ? " and " : ""}`)
			})
			sql = `delete from ${tabName} where ${setStr}`
			console.log(sql)
		} else {
			sql = `delete from ${tabName}`
		}
		let isOpen = isOpenDB(name)
		if (isOpen) {
				plus.sqlite.executeSql({
					name: name,
					sql: sql,
					success: async (e)=> {
						// let a = await closeDB(name)
						resolve({success:true,msg:"执行成功",code:200});
					},
					fail: async (e)=> {
						// let a = await closeDB(name)
						reject(e);
					}
				})
		} else {
				plus.sqlite.openDatabase({
					name: name,
					path: path || `_doc/${name}.db`,
					success: function(res) {
						plus.sqlite.executeSql({
							name: name,
							sql: sql,
							success: async (e)=> {
								// let a = await closeDB(name)
								resolve({success:true,msg:"执行成功",code:200});
							},
							fail: async (e)=> {
								// let a = await closeDB(name)
								reject(e);
							}
						})

					},
					fail: async (e)=> {
						// let a = await closeDB(name)
						reject(e);
					}
				});
			}
	});

}


/**
 * 删除表
 * @param name 数据库名
 * @param table 表名
 * @param path 数据库连接缺省路径
 */
function deleteTable( table,name = store.state.project.projectId, path = "") {
	return new Promise((resolve, reject) => {
		let isOpen = isOpenDB(name)
		if (isOpen) {
			plus.sqlite.executeSql({
				name: name,
				sql: `DROP TABLE ${table}`,
				success: async (e)=> {
					// let a = await closeDB(name)
					resolve(`删除表 ${table}，成功`)
				},
				fail: async (e)=> {
					// let a = await closeDB(name)
					reject(e);
				}
			});
		} else {
			plus.sqlite.openDatabase({ //如果数据库存在则打开，不存在则创建。
				name: name,
				path: path || `_doc/${name}.db`,
				success: function(e) {
					console.log('数据库打开成功');
					//执行 增\删\改 操作的SQL语句
					plus.sqlite.executeSql({
						name: name,
						sql: `DROP TABLE ${table}`,
						success: async (e)=> {
							// let a = await closeDB(name)
							resolve(`删除表 ${table}，成功`)
						},
						fail: async (e)=> {
							// let a = await closeDB(name)
							reject(e);
						}
					});
				},
				fail: async (e)=> {
					// let a = await closeDB(name)
					reject(e);
				}
			});
		}
	})
}

/**
 * 执行自定义SQL
 * @param  name 数据库名
 * @param  dbsql 执行 增\删\改 操作的SQL语句
 */
function executeSql(dbsql, name = store.state.project.projectId,path = "") {
	console.log(dbsql);
	return new Promise((resolve, reject) => {
		// //判断数据库是否打开
		let bool = plus.sqlite.isOpenDatabase({
			name: name,
			path: path || `_doc/${name}.db`
		});
		if (bool) {
			plus.sqlite.executeSql({
				name: name,
				sql: dbsql,
				success: async (e)=> {
					// let a = await closeDB(name)
					resolve(e)
				},
				fail: async (e)=> {
					// let a = await closeDB(name)
					reject(e);
				}
			});
		} else {
			plus.sqlite.openDatabase({ //如果数据库存在则打开，不存在则创建。
				name: name,
				path: path || `_doc/${name}.db`,
				success: function(e) {
					console.log('数据库打开成功');
					//执行 增\删\改 操作的SQL语句
					console.log(dbsql);
					plus.sqlite.executeSql({
						name: name,
						sql: dbsql,
						success: async (e)=> {
							// let a = await closeDB(name)
							resolve(e)
						},
						fail: async (e)=> {
							// let a = await closeDB(name)
							reject(e);
						}
					});
				},
				fail: async (e)=> {
					// let a = await closeDB(name)
					reject(e);
				}
			});
		}
	})
}

/**
 * 执行自定义查询
 * @param {Object} dbName 数据库名
 * @param {Object} selectNcDuli 查询语句
 * @param {*} num 页码
 * @param {*} size 页面大小返回条数
 */
async function selectSql( selectNcDuli,num, size,dbName = store.state.project.projectId, path = "") {
	let sql = selectNcDuli
	// 总页数
	let count = 0
	let total = 0
	// 分页查询起始索引位置
	let numindex = 0
	await queryDiyCount(selectNcDuli,dbName).then((resNum) => {
		// 计算共是多少页
		total = resNum
		count = Math.ceil(resNum / size)
	})
	if (((num - 1) * size) == 0) {
		numindex = 0
	} else {
		numindex = ((num - 1) * size)
	}
	sql += ` limit ${numindex},${size}`

    console.log('自定义查询SQL',sql);
	return new Promise((resolve, reject) => {
		let bool = plus.sqlite.isOpenDatabase({
			name: dbName,
			path: path || `_doc/${dbName}.db`
		})
		console.log('数据库是否打开',bool);
		if (bool) {
			plus.sqlite.selectSql({
				name: dbName,
				sql: sql,
				success: async (e)=> {
					// let a = await closeDB(name)
					resolve({rows:underlineToCamelList(e),code:200,total:total})
				},
				fail: async (e)=> {
					console.log('执行失败1',e)
					// let a = await closeDB(name)
					reject(e);
				}
			});
		} else {
			console.log('数据库重新打开');
			plus.sqlite.openDatabase({
				name: dbName, //这里是数据库的名称
				path: path || `_doc/${dbName}.db`, //_doc是相对路径的应用私有文档目录
				success: function(e) {
					//查询数据
					plus.sqlite.selectSql({
						name: dbName,
						sql: sql,
						success: async (e)=> {
							// let a = await closeDB(name)
							resolve({rows:underlineToCamelList(e),code:200,total:total})
						},
						fail: async (e)=> {
							console.log('执行失败2',e)
							// let a = await closeDB(name)
							reject(e);
						}
					});
				},
				fail: async (e)=> {
					console.log('执行失败3',e)
					// let a = await closeDB(name)
					reject(e);
				}
			});
		}
	})
}

//关闭数据库
function closeDB(dbName) {
	return new Promise((resolve, reject) => {
		plus.sqlite.closeDatabase({
			name: dbName,
			success: function(e) {
				console.log('数据库关闭成功');
				resolve(true)
			},
			fail: function(e) {
				console.log('数据库关闭失败');
				reject(false)
			}
		});
	})

}
export const db = {
	openDB,
	closeDB,
	isOpenDB,
	queryDBTable,
	createTable,
	isTable,
	deleteTable,
	addSaveData,
	selectDataList,
	queryCount,
	updateSqlData,
	deleteSqlData,
	queryDataList,
	executeSql,
	selectSql,
}
