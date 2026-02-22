package com.practicecoding.crmproject.employeecrm.service;

import java.time.Duration;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.practicecoding.crmproject.employeecrm.dao.EmployeeInfoDao;
import com.practicecoding.crmproject.employeecrm.entities.EmployeeInfo;
import xyz.pscoder.cache.Cache;
import xyz.pscoder.cache.CacheBuilder;

import javax.annotation.PostConstruct;

@Service
public class EmployeeInfoServiceImpl implements EmployeeInfoService {

	@Autowired
	private EmployeeInfoDao employeeInfoDao;

	private Cache<Integer,EmployeeInfo> employeeInfoCache;
	private Cache<String,EmployeeInfo> usernameCache;

	@PostConstruct
	public void initCache(){
		this.employeeInfoCache = new CacheBuilder<Integer,EmployeeInfo>()
				.maxSize(100)
				.ttl(Duration.ofMinutes(60))
				.cacheLoader(employeeId -> employeeInfoDao.findById(employeeId))
				.build();

		this.usernameCache = new CacheBuilder<String, EmployeeInfo>()
				.maxSize(100)
				.ttl(Duration.ofMinutes(60))
				.build();
	}
	
	@Override
	@Transactional
	public List<EmployeeInfo> findAll() {
		return employeeInfoDao.findAll();
	}

	@Override
	@Transactional
	public EmployeeInfo findById(int id) {
		return employeeInfoCache.get(id)
				.orElseThrow(()->new RuntimeException("Employee Not Found"));
	}

	@Override
	@Transactional
	public void save(EmployeeInfo employeeInfo) {
		employeeInfoDao.save(employeeInfo);
	}

	@Override
	@Transactional
	public void deleteById(int id) {
		employeeInfoCache.get(id)
				.orElseThrow(()->new RuntimeException("Employee Not Found"));
		employeeInfoDao.deleteById(id);
	}

	@Override
	@Transactional
	public boolean doesEmployeeExist(String firstName, String middleName, String lastName) {
		return employeeInfoDao.doesEmployeeExist(firstName, middleName, lastName);
	}

	@Override
	@Transactional
	public EmployeeInfo findByUsername(String username) {
		EmployeeInfo employeeInfo = usernameCache.get(username)
				.orElse(null);
		if(employeeInfo != null){
			return employeeInfo;
		}
		employeeInfo = employeeInfoDao.findByUsername(username);
		usernameCache.put(username, employeeInfo);
		return employeeInfo;
	}
	
	

}
